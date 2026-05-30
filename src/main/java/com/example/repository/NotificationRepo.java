package com.example.repository;

import com.example.enums.NotificationEventStatus;
import com.example.model.NotificationEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class NotificationRepo {
    private static final Map<UUID, NotificationEvent> notificationDatabase = new ConcurrentHashMap<>();

    private NotificationRepo(){}

    public static void addToDB(NotificationEvent event){
        if(notificationDatabase.containsKey(event.event_id)){
            System.out.println("Event already present in DB");
        }
        notificationDatabase.put(event.event_id, event);
    }

    public static List<NotificationEvent> getEvents(Long startTimeStamp, Long endTimeStamp, NotificationEventStatus status){

        List<NotificationEvent> events = new ArrayList<>();

        for(NotificationEvent event : notificationDatabase.values() ){
            if(event.scheduledTime > startTimeStamp && event.scheduledTime <= endTimeStamp && event.status == status){
                events.add(event);
            }
        }
        return events;
    }

    public static void setNotificationStatus(UUID event_id, NotificationEventStatus status){
        if (notificationDatabase.containsKey(event_id)) {
            notificationDatabase.get(event_id).status = status;
        }
    }

    public static void printAll() {
        System.out.println("--- Notification Repo State ---");
        for (NotificationEvent event : notificationDatabase.values()) {
            System.out.println(event);
        }
        System.out.println("-------------------------------");
    }

    public static boolean eventAlreadyProcesssed(UUID event_id){
        if(notificationDatabase.get(event_id).status == NotificationEventStatus.PROCESSED){
            return true;
        }
        return false;
    }
}