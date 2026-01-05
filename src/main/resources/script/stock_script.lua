-- KEYS[1]: 庫存的 Key (例如 ticket:stock:1001)
-- ARGV[1]: 要扣減的數量 (例如 1)

-- 1. 取得目前庫存 (Redis 存的是字串，轉成數字)
local stock = tonumber(redis.call('get', KEYS[1]))

-- 2. 判斷庫存是否存在且足夠
if (stock and stock >= tonumber(ARGV[1])) then
    -- 3. 庫存足夠，執行扣減
    redis.call('decrby', KEYS[1], ARGV[1])
    return 1 -- 回傳 1 代表搶票成功
else
    -- 4. 庫存不足
    return 0 -- 回傳 0 代表搶票失敗
end