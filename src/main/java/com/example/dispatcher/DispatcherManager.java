package com.example.dispatcher;

import com.example.enums.Channel;
import com.example.queue.NotificationQueue;
import com.example.queue.QueueFactory;
import com.example.worker.Worker;
import com.example.worker.WorkerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DispatcherManager {

    ExecutorService executorService = Executors.newFixedThreadPool(3);

    public void startDispatchers(){

        for(Channel channel : Channel.values()){
            NotificationQueue queue = QueueFactory.getNotificationQueueInstance(channel);
            Worker worker = WorkerFactory.getInstance().get(channel);
            Dispatcher dispatcher = new Dispatcher(queue,worker);
            executorService.submit(dispatcher);
        }

    }

    public void shutdown() {
        executorService.shutdownNow();
    }
}
