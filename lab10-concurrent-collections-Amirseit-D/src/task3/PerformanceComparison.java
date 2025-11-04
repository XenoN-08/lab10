package task3;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class PerformanceComparison {
    // SynchronizedMapCounter
    static class SynchronizedMapCounter {
        private final Map<String, Integer> map = Collections.synchronizedMap(new HashMap<>());
        public void count(String word) {
            synchronized (map) {
                map.put(word, map.getOrDefault(word, 0) + 1);
            }
        }
    }

    // ConcurrentMapCounter
    static class ConcurrentMapCounter {
        private final ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();
        public void count(String word) {
            map.merge(word, 1, Integer::sum);
        }
    }

    // ExplicitLockCounter (synchronized method)
    static class ExplicitLockCounter {
        private final Map<String, Integer> map = new HashMap<>();
        public synchronized void count(String word) {
            map.put(word, map.getOrDefault(word, 0) + 1);
        }
    }

    private static List<String> generateWords(int distinct) {
        List<String> words = new ArrayList<>(distinct);
        for (int i = 0; i < distinct; i++) words.add("word" + i);
        return words;
    }

    private static long runTest(Runnable task, int threads) throws InterruptedException {
        ExecutorService ex = Executors.newFixedThreadPool(threads);
        long start = System.currentTimeMillis();
        for (int i = 0; i < threads; i++) ex.submit(task);
        ex.shutdown();
        ex.awaitTermination(5, TimeUnit.MINUTES);
        long end = System.currentTimeMillis();
        return end - start;
    }

    public static void main(String[] args) throws InterruptedException {
        final int THREADS = 10;
        final int OPS_PER_THREAD = 100_000;
        final List<String> words = generateWords(100);
        final Random rnd = new Random(42);

        // SynchronizedMapCounter test
        SynchronizedMapCounter c1 = new SynchronizedMapCounter();
        Runnable task1 = () -> {
            Random r = new Random();
            for (int i = 0; i < OPS_PER_THREAD; i++) {
                c1.count(words.get(r.nextInt(words.size())));
            }
        };
        long t1 = runTest(task1, THREADS);

        // ConcurrentMapCounter test
        ConcurrentMapCounter c2 = new ConcurrentMapCounter();
        Runnable task2 = () -> {
            Random r = new Random();
            for (int i = 0; i < OPS_PER_THREAD; i++) {
                c2.count(words.get(r.nextInt(words.size())));
            }
        };
        long t2 = runTest(task2, THREADS);

        // ExplicitLockCounter test
        ExplicitLockCounter c3 = new ExplicitLockCounter();
        Runnable task3 = () -> {
            Random r = new Random();
            for (int i = 0; i < OPS_PER_THREAD; i++) {
                c3.count(words.get(r.nextInt(words.size())));
            }
        };
        long t3 = runTest(task3, THREADS);

        System.out.println("SynchronizedMap: " + t1 + " ms");
        System.out.println("ConcurrentHashMap: " + t2 + " ms");
        System.out.println("ExplicitLock: " + t3 + " ms");

        // Determine winner (min time)
        long min = Math.min(t1, Math.min(t2, t3));
        String winner = min == t1 ? "SynchronizedMap" : (min == t2 ? "ConcurrentHashMap" : "ExplicitLock");
        System.out.println("Winner: " + winner);
    }
}
