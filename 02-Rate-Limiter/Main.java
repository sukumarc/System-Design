import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class Main {
    public static class RateLimiter {
        private int requestCount;
        private final int capacity;
        private final Map<Long, Integer> requests;
        private final long windowSize;
        private final ReentrantLock lock = new ReentrantLock();

        public RateLimiter(int capacity, long windowSize) {
            this.capacity = capacity;
            this.windowSize = windowSize;
            this.requests = new HashMap<>();
        }

        public boolean allow() {
            lock.lock();
            try {
                long now = System.currentTimeMillis() / 1000;
                
                // Remove expired entries
                requests.keySet().removeIf(timeStamp -> now - timeStamp >= windowSize);

                // Calculate current request count
                requestCount = 0;
                for (Map.Entry<Long, Integer> entry : requests.entrySet()) {
                    long timeStamp = entry.getKey();
                    if (now - timeStamp < windowSize) {
                        requestCount += entry.getValue();
                    }
                }

                if (requestCount >= capacity) {
                    return false;
                }

                requests.put(now, requests.getOrDefault(now, 0) + 1);
                return true;
            } finally {
                lock.unlock();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Implementing rate limiter");

        RateLimiter rl = new RateLimiter(5, 5);

        for (int i = 0; i <= 10; i++) {
            System.out.println("Request no allow ->\n" + i + " " + rl.allow());
            Thread.sleep(200);
        }

        System.out.println("\nWaiting for window expiry...");
        Thread.sleep(6000);

        for (int i = 11; i <= 15; i++) {
            System.out.printf("Request %d -> %b\n", i, rl.allow());
            Thread.sleep(500);
        }
    }
}
