package com.videostream.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.List;

/**
 * Listens to SQS queue for Rekognition job completion notifications.
 * When SNS/SQS is configured, Rekognition sends completion events here.
 * Also supports polling-based approach as fallback.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SqsListenerService {

    private final SqsClient sqsClient;
    private final RekognitionService rekognitionService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${aws.sqs.queue-url:}")
    private String queueUrl;

    /**
     * Poll SQS every 30 seconds for Rekognition completion messages.
     * Only active when SQS queue URL is configured.
     */
    @Scheduled(fixedDelay = 30000)
    public void pollSqsMessages() {
        if (queueUrl == null || queueUrl.isEmpty()) {
            return; // SQS not configured, skip polling
        }

        try {
            ReceiveMessageRequest receiveRequest = ReceiveMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .maxNumberOfMessages(10)
                    .waitTimeSeconds(5)
                    .build();

            ReceiveMessageResponse response = sqsClient.receiveMessage(receiveRequest);
            List<Message> messages = response.messages();

            for (Message message : messages) {
                processMessage(message);

                // Delete processed message
                DeleteMessageRequest deleteRequest = DeleteMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .receiptHandle(message.receiptHandle())
                        .build();
                sqsClient.deleteMessage(deleteRequest);
            }

        } catch (SqsException e) {
            log.error("Error polling SQS messages", e);
        }
    }

    private void processMessage(Message message) {
        try {
            JsonNode root = objectMapper.readTree(message.body());
            // SNS wraps the message, extract the actual Rekognition notification
            String notificationMessage = root.has("Message")
                    ? root.get("Message").asText()
                    : message.body();

            JsonNode notification = objectMapper.readTree(notificationMessage);
            String jobId = notification.get("JobId").asText();
            String status = notification.get("Status").asText();

            log.info("Received Rekognition notification - JobId: {}, Status: {}", jobId, status);

            if ("SUCCEEDED".equals(status) || "FAILED".equals(status)) {
                rekognitionService.checkAndRetrieveResults(jobId);
            }

        } catch (Exception e) {
            log.error("Error processing SQS message: {}", message.body(), e);
        }
    }
}
