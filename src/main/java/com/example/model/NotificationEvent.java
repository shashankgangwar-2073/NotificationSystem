package com.example.model;

import com.example.enums.Channel;
import com.example.enums.NotificationEventStatus;
import com.example.enums.NotificationType;

import java.util.List;
import java.util.UUID;

public class NotificationEvent {
    public UUID event_id;
    public String user_id;
    public NotificationType type;
    public Channel channel;
    public Long scheduledTime;
    public String body;
    public NotificationEventStatus status;
    public int retries;

    public NotificationEvent(String user_id, NotificationType type, Channel channel, Long scheduledTime, String body){
        this.user_id = user_id;
        this.event_id = UUID.randomUUID();
        this.type = type;
        this.channel = channel;
        this.scheduledTime = scheduledTime;
        this.body = body;
        this.status = NotificationEventStatus.CREATED;
        this.retries = 0;
    }

    @Override
    public String toString() {
        return "NotificationEvent{" +
                "user_id='" + user_id + '\'' +
                ", type=" + type +
                ", channels=" + channel +
                ", status=" + status +
                ", retries=" + retries +
                '}';
    }
}