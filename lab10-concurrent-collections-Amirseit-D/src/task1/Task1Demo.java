package task1;

import java.util.Map;
import java.util.concurrent.*;

public class Task1Demo {
    public static void main(String[] args) throws InterruptedException {
        WebCache cache = new WebCache();
        ExecutorService executor = Executors.newFixedThreadPool(10);

        // Наполняем кеш начальными значениями
        for (int i = 0; i < 20; i++) {
            cache.put("https://example.com/page" + i, "Initial content " + i);
        }

        // Заполняем и читаем в потоках
        for (int i = 0; i < 100; i++) {
            final int urlId = i;
            executor.submit(() -> {
                String url = "https://example.com/page" + (urlId % 20);
                cache.put(url, "Content of page " + urlId);
            });
        }

        for (int i = 0; i < 1000; i++) {
            final int urlId = i;
            executor.submit(() -> {
                String url = "https://example.com/page" + (urlId % 20);
                String content = cache.get(url);
                // маленькая имитация работы с результатом
                if (content != null && content.contains("Content")) {
                    // do nothing, just touch
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("Топ-5 самых популярных страниц:");
        for (Map.Entry<String,Integer> e : cache.getTopAccessed(5).entrySet()) {
            System.out.println(e.getKey() + ": " + e.getValue() + " обращений");
        }
    }
}
