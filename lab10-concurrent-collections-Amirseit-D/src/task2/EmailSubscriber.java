package task2;

public class EmailSubscriber implements Subscriber {
    private final String email;

    public EmailSubscriber(String email) {
        this.email = email;
    }

    @Override
    public void onNotify(String message) {
        try {
            // Симулируем небольшую задержку отправки
            Thread.sleep(10);
        } catch (InterruptedException ignored) {}
        System.out.println("Email sent to " + email + ": " + message);
    }

    @Override
    public String toString() {
        return "EmailSubscriber{" + email + "}";
    }
}
