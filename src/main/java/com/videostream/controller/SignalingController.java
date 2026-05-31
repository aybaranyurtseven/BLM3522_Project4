package com.videostream.controller;

import com.videostream.dto.SignalMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

/**
 * WebRTC signaling controller for exchanging SDP offers/answers and ICE candidates.
 * Uses STOMP over WebSocket for real-time message passing between peers.
 */
@Controller
@Slf4j
public class SignalingController {

    /**
     * Handle a peer joining a room.
     * Broadcasts the join event to all peers in the room.
     */
    @MessageMapping("/signal/join")
    @SendTo("/topic/signal")
    public SignalMessage handleJoinRoom(@Payload SignalMessage message,
                                        SimpMessageHeaderAccessor headerAccessor) {
        String sessionId = headerAccessor.getSessionId();
        message.setSenderId(sessionId);
        log.info("Peer {} joined room: {}", sessionId, message.getRoomId());
        return message;
    }

    /**
     * Handle SDP offer from a peer.
     * Forwards the offer to all peers in the topic.
     */
    @MessageMapping("/signal/offer")
    @SendTo("/topic/signal")
    public SignalMessage handleOffer(@Payload SignalMessage message,
                                     SimpMessageHeaderAccessor headerAccessor) {
        message.setSenderId(headerAccessor.getSessionId());
        log.debug("SDP offer from peer: {}", message.getSenderId());
        return message;
    }

    /**
     * Handle SDP answer from a peer.
     */
    @MessageMapping("/signal/answer")
    @SendTo("/topic/signal")
    public SignalMessage handleAnswer(@Payload SignalMessage message,
                                      SimpMessageHeaderAccessor headerAccessor) {
        message.setSenderId(headerAccessor.getSessionId());
        log.debug("SDP answer from peer: {}", message.getSenderId());
        return message;
    }

    /**
     * Handle ICE candidate from a peer.
     */
    @MessageMapping("/signal/ice-candidate")
    @SendTo("/topic/signal")
    public SignalMessage handleIceCandidate(@Payload SignalMessage message,
                                            SimpMessageHeaderAccessor headerAccessor) {
        message.setSenderId(headerAccessor.getSessionId());
        log.debug("ICE candidate from peer: {}", message.getSenderId());
        return message;
    }

    /**
     * Handle a peer leaving a room.
     */
    @MessageMapping("/signal/leave")
    @SendTo("/topic/signal")
    public SignalMessage handleLeaveRoom(@Payload SignalMessage message,
                                         SimpMessageHeaderAccessor headerAccessor) {
        message.setSenderId(headerAccessor.getSessionId());
        log.info("Peer {} left room: {}", message.getSenderId(), message.getRoomId());
        return message;
    }
}
