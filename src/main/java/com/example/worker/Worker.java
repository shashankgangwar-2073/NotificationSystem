package com.example.worker;

import com.example.model.NotificationEvent;

public interface Worker {
    void sendNotifiction(NotificationEvent event) throws Exception;
}