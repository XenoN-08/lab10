package task1;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * WebCache — простой потокобезопасный кеш URL -> content
 * Счётчики обращений хранятся в другом ConcurrentHashMap и увеличиваются атомарно через merge.
 */
public class WebCache {
    private final ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Integer> accessCount = new ConcurrentHashMap<>();

    public WebCache() {}

    /**
     * Получает содержимое страницы из кеша. Увеличивает счётчик обращений атомарно.
     * @param url URL
     * @return содержимое или null
     */
    public String get(String url) {
        // Атомарно увеличиваем счётчик — merge создаёт ключ если его нет
        accessCount.merge(url, 1, Integer::sum);
        return cache.get(url);
    }

    /**
     * Кладёт содержимое в кеш.
     * @param url URL
     * @param content содержимое
     */
    public void put(String url, String content) {
        cache.put(url, content);
    }

    /**
     * Возвращает количество обращений (0 если нет).
     * @param url URL
     * @return количество обращений
     */
    public int getAccessCount(String url) {
        return accessCount.getOrDefault(url, 0);
    }

    /**
     * Возвращает топ-N по количеству обращений.
     * @param n сколько вернуть
     * @return отсортированная карта URL -> count (по убыванию)
     */
    public Map<String, Integer> getTopAccessed(int n) {
        return accessCount.entrySet()
                .stream()
                .sorted(Map.Entry.<String,Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(n)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a,b) -> a,
                        LinkedHashMap::new
                ));
    }
}
