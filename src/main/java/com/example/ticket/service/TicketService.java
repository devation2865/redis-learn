package com.example.ticket.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class TicketService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    // 注意：這裡用 StringRedisTemplate，因為我們操作的是純數值，不需要 JSON 序列化那些 @class 資訊

    private DefaultRedisScript<Long> stockScript;

    /**
     * 系統啟動時，預先載入 Lua 腳本
     * 這樣效能最好，不用每次請求都去讀檔案
     */
    @PostConstruct
    public void init() {
        stockScript = new DefaultRedisScript<>();
        stockScript.setResultType(Long.class); // 設定回傳值型別 (對應 Lua 的 return 1 或 0)
        stockScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("scripts/stock_script.lua")));
    }

    /**
     * 搶票核心方法
     * @param ticketId 票的 ID
     * @param count 購買數量
     * @return true 代表搶到了, false 代表沒庫存
     */
    public boolean grabTicket(String ticketId, int count) {
        // 1. 準備 Key
        String stockKey = "ticket:stock:" + ticketId;

        // 2. 執行 Lua 腳本
        // execute(script, keys, args...)
        Long result = stringRedisTemplate.execute(
                stockScript,
                Collections.singletonList(stockKey), // KEYS[1]
                String.valueOf(count)               // ARGV[1]
        );

        return result != null && result == 1;
    }
    
    // 初始化庫存的方法 (方便我們測試用)
    public void initStock(String ticketId, int amount) {
        stringRedisTemplate.opsForValue().set("ticket:stock:" + ticketId, String.valueOf(amount));
    }
}