package com.example.worker;

import com.example.model.NotificationEvent;
import java.util.Random;

public class EmailWorker implements Worker{
    private final Random random = new Random();

    @Override
    public void sendNotifiction(NotificationEvent event) throws Exception {
        if(event.user_id.equals("failure_user") ){
            throw new Exception("Simulated Email failure for this user");
        }
        if (random.nextInt(10) < 2) { // 20% chance to fail
            throw new Exception("Simulated Email failure");
        }
        System.out.println("Sent email notification, user_id: " + event.user_id);
    }
}