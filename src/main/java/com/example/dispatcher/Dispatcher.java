package com.example.dispatcher;

import com.example.constant.Constants;
import com.example.enums.Channel;
import com.example.enums.NotificationEventStatus;
import com.example.model.NotificationEvent;
import com.example.queue.NotificationQueue;
import com.example.repository.NotificationRepo;
import com.example.worker.Worker;

import java.time.Instant;

public class Dispatcher implements Runnable{
    private final NotificationQueue queue;
    private final Worker worker;

    public Dispatcher(NotificationQueue queue, Worker worker) {
        this.queue = queue;
        this.worker = worker;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            NotificationEvent event = null;
            try {
                Long now = Instant.now().getEpochSecond();
                event = queue.getInstance().poll();

                if (event == null) {
                    Thread.sleep(1000);
                    continue;
                }
                if(event.scheduledTime > now){
                    queue.publish(event);
                    Thread.sleep(1000);
                    continue;
                }

                if(NotificationRepo.eventAlreadyProcesssed(event.event_id)){
                    continue;
                }
                worker.sendNotifiction(event);
                NotificationRepo.setNotificationStatus(event.event_id, NotificationEventStatus.PROCESSED);

            } catch (Exception e) {
                if(event != null){
                    handleRetry(event);
                }
//                e.printStackTrace();
            }
        }

    }

    public void handleRetry(NotificationEvent event){
        if(event.retries == Constants.MAX_RETRIES){
            System.out.println("Max retries reached for event: "+event);
            NotificationRepo.setNotificationStatus(event.event_id, NotificationEventStatus.FAILED);
            return;
        }
        event.retries++;
        event.scheduledTime = Instant.now().getEpochSecond() + 15;
        queue.publish(event);

        System.out.println("Moved to queue to retry=" + event);
    }

}
