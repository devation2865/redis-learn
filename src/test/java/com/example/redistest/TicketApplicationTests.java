package com.example.redistest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import com.example.ticket.RedistestApplication;
import com.example.ticket.service.TicketService;

@SpringBootTest(classes = RedistestApplication.class)
class TicketApplicationTests {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TicketService ticketService;

    @Test
    void testRedisConnection() {
        // 1. 寫入資料
        String key = "test:user:1";
        User user = new User("阿信", 18); // 假設你有一個簡單的 User class
        
        System.out.println("開始寫入 Redis...");
        redisTemplate.opsForValue().set(key, user);

        // 2. 讀取資料
        System.out.println("開始讀取 Redis...");
        User result = (User) redisTemplate.opsForValue().get(key);
        
        System.out.println("讀取結果：" + result);
        
        // 3. 驗證 (請同時打開你的 Terminal 執行 redis-cli get test:user:1)
    }

    // 簡單的內部類別用於測試
    static class User {
        public String name;
        public int age;
        
        public User() {} // Jackson 需要無參建構子
        public User(String name, int age) { this.name = name; this.age = age; }
        
        @Override
        public String toString() { return "User{name='" + name + "', age=" + age + "}"; }
    }

    @Test
    void testHighConcurrencyGrab() throws InterruptedException {
        String ticketId = "2024";
        int totalStock = 100;
        int userCount = 200; // 模擬 200 人搶 100 張票

        // 1. 初始化庫存
        ticketService.initStock(ticketId, totalStock);
        System.out.println("初始庫存：" + totalStock);

        // 2. 模擬多執行緒併發 (使用 CountDownLatch 確保同時開跑)
        java.util.concurrent.CountDownLatch startSignal = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch doneSignal = new java.util.concurrent.CountDownLatch(userCount);
        
        java.util.concurrent.atomic.AtomicInteger successCount = new java.util.concurrent.atomic.AtomicInteger(0);
        java.util.concurrent.atomic.AtomicInteger failCount = new java.util.concurrent.atomic.AtomicInteger(0);

        for (int i = 0; i < userCount; i++) {
            new Thread(() -> {
                try {
                    startSignal.await(); // 等待發令槍響
                    boolean success = ticketService.grabTicket(ticketId, 1);
                    if (success) {
                        successCount.incrementAndGet();
                    } else {
                        failCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } finally {
                    doneSignal.countDown();
                }
            }).start();
        }

        // 3. 發令槍響，所有人同時搶票！
        System.out.println("3...2...1... 開搶！");
        startSignal.countDown();
        
        // 4. 等待所有人都搶完
        doneSignal.await();

        // 5. 輸出結果
        System.out.println("搶票結束！");
        System.out.println("成功搶到人數：" + successCount.get());
        System.out.println("失敗人數：" + failCount.get());

        // 6. 驗證：成功人數應該等於庫存量 (100)，不能多也不能少
        if (successCount.get() == totalStock) {
            System.out.println("✅ 測試通過！沒有超賣！");
        } else {
            System.err.println("❌ 測試失敗！發生超賣或少賣！");
        }
    }

}

