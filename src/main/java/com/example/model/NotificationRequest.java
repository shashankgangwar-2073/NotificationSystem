package com.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.enums.Channel;
import com.example.enums.NotificationType;

import java.util.List;

public class NotificationRequest {
    @JsonProperty("user_id")
    public String userId;
    @JsonProperty("type")
    public NotificationType type;
    @JsonProperty("channels")
    public List<Channel> channels;
    @JsonProperty("scheduled_time")
    public Long scheduledTime;
    @JsonProperty("body")
    public String body;

    public NotificationRequest(String uid, NotificationType type, List<Channel> channels, Long scheduledTime, String body){
        this.userId = uid;
        this.type = type;
        this.channels = channels;
        this.scheduledTime = scheduledTime;
        this.body = body;
    }
    
    public NotificationRequest(){}
}