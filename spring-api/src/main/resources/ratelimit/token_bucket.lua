-- Token bucket chạy NGUYÊN TỬ trong Redis: cả đoạn script chạy liền một mạch,
-- không request nào chen vào giữa lúc đọc và ghi, nên không cần khóa.
--
-- KEYS[1] = khóa của thùng, ví dụ rl:write:203.0.113.7
-- ARGV[1] = capacity (số lượt tối đa dồn được)
-- ARGV[2] = refill per second (số lượt hồi mỗi giây, có thể là số lẻ)
--
-- Trả về {allowed (1/0), remaining, retryAfterSeconds}

local key = KEYS[1]
local capacity = tonumber(ARGV[1])
local refill = tonumber(ARGV[2])

-- Lấy giờ của chính Redis, không lấy giờ của app: 3 bản app có đồng hồ lệch nhau
-- thì vẫn tính trên một đồng hồ duy nhất.
local t = redis.call('TIME')
local now = tonumber(t[1]) * 1000 + math.floor(tonumber(t[2]) / 1000)   -- mili giây

local state = redis.call('HMGET', key, 'tokens', 'ts')
local tokens = tonumber(state[1]) or capacity
local ts = tonumber(state[2]) or now

-- Cộng bù số lượt đã hồi từ lần gọi trước tới giờ, không vượt quá capacity.
tokens = math.min(capacity, tokens + math.max(0, now - ts) / 1000 * refill)

local allowed = 0
local retry = 0
if tokens >= 1 then
    tokens = tokens - 1
    allowed = 1
else
    retry = math.max(1, math.ceil((1 - tokens) / refill))
end

redis.call('HSET', key, 'tokens', tostring(tokens), 'ts', tostring(now))
-- Thùng bị bỏ quên sẽ tự hết hạn sau khoảng thời gian đủ để hồi đầy + 1 giây,
-- nên Redis không phình ra theo số IP từng ghé.
redis.call('PEXPIRE', key, math.ceil(capacity / refill * 1000) + 1000)

return {allowed, math.floor(tokens), retry}
