package com.example.queue;

import com.example.enums.Channel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class QueueFactory {
    private static final Map<Channel, NotificationQueue> queueFactory = new ConcurrentHashMap<>();

    static{
        for(Channel channel : Channel.values()){
            queueFactory.put(channel, new NotificationQueue());
        }
    }
    private QueueFactory(){}

    public static Map<Channel, NotificationQueue> getQueueFactoryInstance(){
        return queueFactory;
    }

    public static NotificationQueue getNotificationQueueInstance(Channel channel){
        return queueFactory.get(channel);
    }

}
