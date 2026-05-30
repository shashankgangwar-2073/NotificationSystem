//package com.example.dispatcher;
//
//import com.example.constant.Constants;
//import com.example.enums.Channel;
//import com.example.enums.NotificationEventStatus;
//import com.example.model.NotificationEvent;
//import com.example.queue.NotificationQueue;
//import com.example.repository.NotificationRepo;
//import com.example.worker.Worker;
//import com.example.worker.WorkerFactory;
//
//import java.time.Instant;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.concurrent.Callable;
//import java.util.concurrent.ExecutionException;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//import java.util.concurrent.Future;
//import java.util.concurrent.PriorityBlockingQueue;
//
//public class NotificationDispatcher implements Runnable {
//
//    private final PriorityBlockingQueue<NotificationEvent> queue = NotificationQueue.getInstance();
//    private final ExecutorService smsExecutor = Executors.newFixedThreadPool(5);
//    private final ExecutorService pushExecutor = Executors.newFixedThreadPool(5);
//    private final ExecutorService mailExecutor = Executors.newFixedThreadPool(5);
//
//    @Override
//    public void run() {
//
//        while (!Thread.currentThread().isInterrupted()) {
//
//            try {
//
//                long now = Instant.now().getEpochSecond();
//
//                NotificationEvent event = queue.peek();
//
//                if (event == null) {
//                    Thread.sleep(1000);
//                    continue;
//                }
//
//                if (event.scheduledTime > now) {
//                    Thread.sleep(1000);
//                    continue;
//                }
//
//                queue.poll();
//
//                if (event == null) {
//                    continue;
//                }
//
//                if(NotificationRepo.eventAlreadyProcesssed(event.event_id)){
//                    continue;
//                }
//
//                Channel channel = event.channel;
//
//                Worker worker = WorkerFactory.getInstance().get(channel);
//
//                Runnable task = () -> {
//                    try {
//                        worker.sendNotifiction(event);
//                        NotificationRepo.setNotificationStatus(event.event_id, NotificationEventStatus.PROCESSED);
//
//                    } catch (Exception e) {
//                        handleFailure(event);
//                        System.out.println("Failed for " + channel + " : " + e.getMessage());
//                    }
//                };
//
//                switch (channel) {
//
//                    case SMS:
//                        smsExecutor.submit(task);
//                        break;
//
//                    case PUSH:
//                        pushExecutor.submit(task);
//                        break;
//
//                    case MAIL:
//                        mailExecutor.submit(task);
//                        break;
//                }
//
//            } catch (InterruptedException e) {
//                Thread.currentThread().interrupt();
//                break;
//
//            } catch (Exception e) {
//                e.printStackTrace();
//
//            }
//
//        }
//
//        smsExecutor.shutdown();
//        pushExecutor.shutdown();
//        mailExecutor.shutdown();
//    }
//
//    private void handleFailure(NotificationEvent event) {
//        event.retries++;
//        if (event.retries > Constants.MAX_RETRIES) {
//            System.out.println("Event failed permanently " + event.event_id);
//            NotificationRepo.setNotificationStatus(event.event_id, NotificationEventStatus.FAILED);
//            return;
//        }
//
//        event.scheduledTime = Instant.now().getEpochSecond() + 15;
//        NotificationQueue.publish(event);
//
//        System.out.println("Moved to queue to retry=" + event.retries);
//    }
//}