package task2;

public class Task2Demo {
    public static void main(String[] args) throws InterruptedException {
        NotificationSystem system = new NotificationSystem();

        Thread subscriberThread = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                system.subscribe(new EmailSubscriber("user" + i + "@example.com"));
                try { Thread.sleep(5); } catch (InterruptedException ignored) {}
            }
        });

        Thread notifierThread = new Thread(() -> {
            for (int i = 0; i < 50; i++) {
                system.notifyAllSubscribers("Уведомление #" + i);
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
            }
        });

        Thread unsubscriberThread = new Thread(() -> {
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            // удаляем каждого 10-го подписчика
            for (int i = 0; i < 100; i += 10) {
                system.unsubscribe(new EmailSubscriber("user" + i + "@example.com"));
                try { Thread.sleep(2); } catch (InterruptedException ignored) {}
            }
        });

        subscriberThread.start();
        notifierThread.start();
        unsubscriberThread.start();

        subscriberThread.join();
        notifierThread.join();
        unsubscriberThread.join();

        System.out.println("Итого подписчиков: " + system.getSubscriberCount());
    }
}
