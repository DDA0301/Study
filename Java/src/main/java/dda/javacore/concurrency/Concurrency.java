package dda.javacore.concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/** Thread, Executor, synchronization, lock, atomics và concurrent collections. */
public class Concurrency {
    public static void main(String[] args) throws Exception {
        // ThreadPool tách tác vụ khỏi luồng OS và tái sử dụng luồng.
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            for (int i = 1; i <= 5; i++) {
                int taskId = i;
                pool.submit(() -> System.out.println("Task " + taskId + " chạy trên " + Thread.currentThread().getName()));
            }

            // Callable trả kết quả qua Future; Future.get() có thể block.
            Future<Integer> future = pool.submit(() -> {
                Thread.sleep(100);
                return 42;
            });
            System.out.println("Future result: " + future.get(1, TimeUnit.SECONDS));

            // CountDownLatch chờ đủ số sự kiện trước khi tiếp tục.
            CountDownLatch latch = new CountDownLatch(3);
            for (int i = 0; i < 3; i++) pool.submit(() -> {
                try { Thread.sleep(20); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                latch.countDown();
            });
            latch.await(2, TimeUnit.SECONDS);
            System.out.println("Latch đã hoàn thành: " + (latch.getCount() == 0));

            // Semaphore giới hạn số luồng truy cập tài nguyên đồng thời.
            Semaphore semaphore = new Semaphore(2);
            for (int i = 0; i < 4; i++) {
                pool.submit(() -> {
                    try {
                        semaphore.acquire();
                        System.out.println("Semaphore acquired by " + Thread.currentThread().getName());
                        Thread.sleep(30);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        semaphore.release();
                    }
                });
            }

            // CompletableFuture hỗ trợ pipeline bất đồng bộ.
            CompletableFuture<String> async = CompletableFuture.supplyAsync(() -> "Java")
                    .thenApply(name -> name + " 25")
                    .thenApply(String::toUpperCase);
            System.out.println("CompletableFuture: " + async.get());
        } finally {
            pool.shutdown();
            pool.awaitTermination(3, TimeUnit.SECONDS);
        }

        // AtomicInteger không cần synchronized cho CAS increment.
        AtomicInteger counter = new AtomicInteger();
        Thread t1 = new Thread(() -> { for (int i = 0; i < 1000; i++) counter.incrementAndGet(); });
        Thread t2 = new Thread(() -> { for (int i = 0; i < 1000; i++) counter.incrementAndGet(); });
        t1.start(); t2.start(); t1.join(); t2.join();
        System.out.println("Atomic counter: " + counter.get());

        ReentrantLock lock = new ReentrantLock();
        int[] protectedValue = {0};
        Runnable update = () -> {
            lock.lock();
            try { protectedValue[0]++; } finally { lock.unlock(); }
        };
        Thread a = new Thread(update);
        Thread b = new Thread(update);
        a.start(); b.start(); a.join(); b.join();
        System.out.println("Lock protected value: " + protectedValue[0]);

        // synchronized đảm bảo atomic section và memory visibility.
        SynchronizedCounter sync = new SynchronizedCounter();
        Thread c = new Thread(() -> { for (int i = 0; i < 1000; i++) sync.increment(); });
        Thread d = new Thread(() -> { for (int i = 0; i < 1000; i++) sync.increment(); });
        c.start(); d.start(); c.join(); d.join();
        System.out.println("Synchronized counter: " + sync.get());

        // volatile phù hợp cờ/visibility đơn giản, không thay cho atomic compound operation.
        System.out.println("Khuyến nghị: tránh Thread.stop/suspend; luôn restore interrupt flag.");
    }

    static class SynchronizedCounter {
        private int value;
        public synchronized void increment() { value++; }
        public synchronized int get() { return value; }
    }
}
