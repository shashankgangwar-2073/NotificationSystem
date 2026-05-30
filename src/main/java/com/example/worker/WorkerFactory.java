package com.example.worker;

import com.example.enums.Channel;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WorkerFactory{
    private static final Map<Channel, Worker> workerFactory = new ConcurrentHashMap<>();
    static {
        workerFactory.put(Channel.SMS,new SMSWorker());
        workerFactory.put(Channel.PUSH,new PushWorker());
        workerFactory.put(Channel.MAIL,new EmailWorker());
    }

    public static Map<Channel, Worker> getInstance(){
        return workerFactory;
    }
}