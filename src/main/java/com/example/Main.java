package com.example;

import com.example.controller.NotificationController;
import com.example.cron.NotificationCron;
import com.example.dispatcher.DispatcherManager;
import com.example.repository.NotificationRepo;

import java.time.Instant;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

    public static void main(String[] args) {
        // Start dispatcher manager
        DispatcherManager dispatcherManager = new DispatcherManager();
        dispatcherManager.startDispatchers();

        // Start cron
        ExecutorService cronExecutor = Executors.newSingleThreadExecutor();
        cronExecutor.submit(new NotificationCron());

        // Setup controller
        NotificationController controller = new NotificationController();

        // Send some notifications
        sendSampleNotifications(controller);

        // Wait for user input to shut down
        System.out.println("Application started. Press Enter to shut down.");
        try (Scanner scanner = new Scanner(System.in)) {
            scanner.nextLine();
        }

        // Shutdown
        System.out.println("Shutting down...");
        dispatcherManager.shutdown();
        cronExecutor.shutdownNow();

        System.out.println("Application stopped.");
        NotificationRepo.printAll();
    }

    private static void sendSampleNotifications(NotificationController controller) {
        long currentTime = Instant.now().getEpochSecond();

        // Immediate notification
        String notification1 = """
                {
                    "user_id":"USER_1",
                    "type":"ALERT",
                    "channels":["SMS","PUSH"],
                    "scheduled_time": %d,
                    "body":"Payment successful"
                }
                """.formatted(currentTime);

        // Scheduled notification
        String notification2 = """
                {
                    "user_id":"USER_2",
                    "type":"PROMOTIONAL",
                    "channels":["MAIL"],
                    "scheduled_time": %d,
                    "body":"Flat 50 percent OFF"
                }
                """.formatted(currentTime + 30);

        // Multi-channel scheduled notification
        String notification3 = """
                {
                    "user_id":"USER_3",
                    "type":"TRANSACTIONAL",
                    "channels":["SMS","MAIL","PUSH"],
                    "scheduled_time": %d,
                    "body":"Order shipped"
                }
                """.formatted(currentTime + 10);

        // A notification designed to fail for testing retry logic
        String notification4 = """
                {
                    "user_id":"failure_user",
                    "type":"TRANSACTIONAL",
                    "channels":["SMS"],
                    "scheduled_time": %d,
                    "body":"This one will fail"
                }
                """.formatted(currentTime);

        controller.processNotification(notification1);
        controller.processNotification(notification2);
        controller.processNotification(notification3);
        controller.processNotification(notification4);
    }
}
