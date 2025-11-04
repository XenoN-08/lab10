package task2;

import java.util.concurrent.CopyOnWriteArrayList;

public class NotificationSystem {
    private final CopyOnWriteArrayList<Subscriber> subscribers = new CopyOnWriteArrayList<>();

    public void subscribe(Subscriber s) {
        subscribers.addIfAbsent(s);
    }

    public void unsubscribe(Subscriber s) {
        subscribers.remove(s);
    }

    public void notifyAllSubscribers(String message) {
        for (Subscriber s : subscribers) {
            s.onNotify(message);
        }
    }

    public int getSubscriberCount() {
        return subscribers.size();
    }
}
