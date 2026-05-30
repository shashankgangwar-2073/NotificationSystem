package com.example.service;

import com.example.constant.Constants;
import com.example.enums.Channel;
import com.example.enums.NotificationEventStatus;
import com.example.model.NotificationEvent;
import com.example.model.NotificationRequest;
import com.example.queue.NotificationQueue;
import com.example.queue.QueueFactory;
import com.example.repository.NotificationRepo;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;

public class NotificationService {

    public void processNotification(String rawNotification){

        try{
            ObjectMapper objectMapper = new ObjectMapper();
            NotificationRequest notificationRequest = objectMapper.readValue(rawNotification, NotificationRequest.class);

            long currTime = Instant.now().getEpochSecond();

            for(Channel channel : notificationRequest.channels){
                NotificationEvent event = new NotificationEvent(
                        notificationRequest.userId,
                        notificationRequest.type,
                        channel,
                        notificationRequest.scheduledTime,
                        notificationRequest.body
                );
                if(event.scheduledTime <= currTime + Constants.CRON_TIME_INTERVAL_SEC ){
                    event.status = NotificationEventStatus.QUEUED;

                    QueueFactory.getNotificationQueueInstance(channel).publish(event); // publish to the particular queue
                }
                NotificationRepo.addToDB(event);
            }

        } catch(Exception e){
            System.out.println("Invalid request, failed to parse JSON.");
            e.printStackTrace();
        }

    }
}