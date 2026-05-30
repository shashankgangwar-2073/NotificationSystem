package com.example.controller;

import com.example.service.NotificationService;

public class NotificationController{
    NotificationService notificationService;

    public NotificationController(){
        notificationService = new NotificationService();
    }

    public void processNotification(String rawNotification){
        notificationService.processNotification(rawNotification);
    }
}