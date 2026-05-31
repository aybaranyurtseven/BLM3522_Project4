package com.videostream.model;

public enum VideoStatus {
    PENDING,      // Upload URL generated, waiting for upload
    UPLOADED,     // Upload confirmed
    PROCESSING,   // Being analyzed by Rekognition
    READY,        // Analysis complete, ready to view
    ERROR         // An error occurred
}
