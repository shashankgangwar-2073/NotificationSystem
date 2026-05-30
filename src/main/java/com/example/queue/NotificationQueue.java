package com.example.queue;

import com.example.model.NotificationEvent;

import java.util.Comparator;
import java.util.concurrent.PriorityBlockingQueue;

public class NotificationQueue {
    private final PriorityBlockingQueue<NotificationEvent> notificationQueue = new PriorityBlockingQueue<>(
            11,
            Comparator.comparingLong(a -> a.scheduledTime)
    );

    public NotificationQueue(){}

    public PriorityBlockingQueue<NotificationEvent> getInstance(){
        return notificationQueue;
    }

    public void publish(NotificationEvent event){
        notificationQueue.add(event);
    }
}