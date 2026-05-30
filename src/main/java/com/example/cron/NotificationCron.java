package com.example.cron;

import com.example.constant.Constants;
import com.example.enums.NotificationEventStatus;
import com.example.model.NotificationEvent;
import com.example.queue.NotificationQueue;
import com.example.queue.QueueFactory;
import com.example.repository.NotificationRepo;

import java.time.Instant;
import java.util.List;

public class NotificationCron implements Runnable {

    public void run (){
        while(!Thread.currentThread().isInterrupted()){

            Long startTime = Instant.now().getEpochSecond();
            Long endtime = Instant.now().getEpochSecond() + Constants.CRON_TIME_INTERVAL_SEC;
            List<NotificationEvent> eventsToPublish = NotificationRepo.getEvents(startTime, endtime, NotificationEventStatus.CREATED);

            for(NotificationEvent event : eventsToPublish){
                System.out.println("Publishing event through cron "+event);
                NotificationQueue queue = QueueFactory.getNotificationQueueInstance(event.channel);
                queue.publish(event);
                NotificationRepo.setNotificationStatus(event.event_id, NotificationEventStatus.QUEUED);
            }

            try{
                Thread.sleep(Constants.CRON_TIME_INTERVAL_SEC*1000L);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Error in thread sleep " + e);
            }

        }

    }

}