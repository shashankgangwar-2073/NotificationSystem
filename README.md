# Notification System

This is a multi-channel, asynchronous notification system built in Java. It is designed to handle both immediate and scheduled notifications across various channels such as SMS, Push, and Email. The architecture leverages multiple priority queues, dedicated dispatchers, and an in-memory repository to simulate robust scheduling and retry mechanisms.

## Features

- **Multi-Channel Support**: Easily process notifications for SMS, PUSH, and MAIL concurrently.
- **Scheduled Dispatch**: Notifications can be scheduled for a future time. A cron job ensures they are queued when their time arrives.
- **Priority Queues**: Each channel has its own dedicated priority queue, sorting notifications by their scheduled time.
- **Retry Mechanism**: In case of a worker failure, the system will automatically retry processing the event up to a configured maximum number of retries before marking it as `FAILED`.
- **Clean Architecture**: Separated concerns via Controllers, Services, Repositories, Cron jobs, Queues, and distinct Workers.

## Block Diagram

Below is the high-level architecture block diagram demonstrating the components and their interactions:

```mermaid
graph TD
    Client((Client)) -->|JSON Request| Controller[NotificationController]
    Controller --> Service[NotificationService]
    
    Service -->|Save to DB| Repo[(NotificationRepo)]
    Service -->|Route Immediate to Queue| QF[QueueFactory]
    
    Cron[NotificationCron] -->|Fetch scheduled events| Repo
    Cron -->|Route Scheduled to Queue| QF
    
    QF -->|SMS Queue| Q_SMS[NotificationQueue SMS]
    QF -->|Push Queue| Q_PUSH[NotificationQueue PUSH]
    QF -->|Email Queue| Q_MAIL[NotificationQueue MAIL]
    
    DM[DispatcherManager] -->|Starts Dispatchers| DispatcherSMS[Dispatcher SMS]
    DM -->|Starts Dispatchers| DispatcherPush[Dispatcher PUSH]
    DM -->|Starts Dispatchers| DispatcherMail[Dispatcher MAIL]
    
    Q_SMS --> DispatcherSMS
    Q_PUSH --> DispatcherPush
    Q_MAIL --> DispatcherMail
    
    DispatcherSMS -->|Invoke| WorkerSMS[SMSWorker]
    DispatcherPush -->|Invoke| WorkerPush[PushWorker]
    DispatcherMail -->|Invoke| WorkerMail[EmailWorker]
    
    WorkerSMS -.->|Update Status| Repo
    WorkerPush -.->|Update Status| Repo
    WorkerMail -.->|Update Status| Repo
```

## Sequence Diagram

The following sequence diagram outlines the flow of a notification request from inception to dispatch:

```mermaid
sequenceDiagram
    actor Client
    participant Controller as NotificationController
    participant Service as NotificationService
    participant Repo as NotificationRepo
    participant QF as QueueFactory
    participant Cron as NotificationCron
    participant Dispatcher as Dispatcher (per Channel)
    participant Worker as Worker

    Client->>Controller: processNotification(JSON)
    Controller->>Service: processNotification(JSON)
    Service->>Service: Parse JSON to NotificationRequest
    
    loop For each Channel in Request
        Service->>Service: Create NotificationEvent
        Service->>Repo: addToDB(event)
        alt is Immediate or near future
            Service->>QF: getNotificationQueueInstance(channel)
            QF-->>Service: NotificationQueue
            Service->>NotificationQueue: publish(event)
        end
    end
    
    Note over Cron, Repo: Cron runs periodically (e.g., every 60s)
    Cron->>Repo: getEvents(startTime, endTime, CREATED)
    Repo-->>Cron: List<NotificationEvent>
    loop For each fetched Event
        Cron->>QF: getNotificationQueueInstance(event.channel)
        QF-->>Cron: NotificationQueue
        Cron->>NotificationQueue: publish(event)
        Cron->>Repo: setNotificationStatus(QUEUED)
    end
    
    Note over Dispatcher, Worker: Dispatcher runs continuously per Channel
    loop Poll Queue
        Dispatcher->>NotificationQueue: poll()
        NotificationQueue-->>Dispatcher: NotificationEvent
        alt is ScheduledTime <= Now
            Dispatcher->>Worker: sendNotification(event)
            alt Success
                Worker-->>Dispatcher: Success
                Dispatcher->>Repo: setNotificationStatus(PROCESSED)
            else Exception Thrown
                Worker--xDispatcher: Exception
                Dispatcher->>Dispatcher: handleRetry(event)
                alt Retries < MAX_RETRIES
                    Dispatcher->>NotificationQueue: publish(event) (delayed)
                else Retries >= MAX_RETRIES
                    Dispatcher->>Repo: setNotificationStatus(FAILED)
                end
            end
        else ScheduledTime > Now
            Dispatcher->>NotificationQueue: publish(event)
        end
    end
```

## Project Structure

- **`com.example.controller`**: Entry point to receive notification requests.
- **`com.example.service`**: Business logic to parse JSON and route events.
- **`com.example.repository`**: In-memory storage for notification tracking.
- **`com.example.queue`**: Thread-safe priority queues separated by channel.
- **`com.example.dispatcher`**: Thread pools and dispatch loops that pull from the queues and execute workers.
- **`com.example.worker`**: Individual channel handlers (SMS, Push, Email) with simulated failure logic for testing.
- **`com.example.cron`**: Periodic background task to sweep pending events into the queue.
- **`com.example.model` & `enums`**: Data objects representing requests, events, and statuses.