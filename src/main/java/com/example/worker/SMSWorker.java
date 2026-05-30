package com.example.worker;

import com.example.model.NotificationEvent;
import java.util.Random;

public class SMSWorker implements Worker{
    private final Random random = new Random();

    @Override
    public void sendNotifiction(NotificationEvent event) throws Exception {
        if (random.nextInt(10) < 2) { // 20% chance to fail
            throw new Exception("Simulated SMS failure");
        }
        System.out.println("Sent sms notification, user_id: " + event.user_id);
    }
}