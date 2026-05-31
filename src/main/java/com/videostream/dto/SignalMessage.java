package com.videostream.dto;

import lombok.Data;

@Data
public class SignalMessage {
    private String type;      // OFFER, ANSWER, ICE_CANDIDATE, JOIN_ROOM, LEAVE_ROOM
    private String roomId;
    private String senderId;
    private Object payload;   // SDP or ICE candidate data
}
