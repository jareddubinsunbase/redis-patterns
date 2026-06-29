-- Sliding window log: KEYS[1]=key ARGV[1]=now_ms ARGV[2]=window_sec ARGV[3]=limit ARGV[4]=member
local now = tonumber(ARGV[1])
local windowMs = tonumber(ARGV[2]) * 1000
local limit = tonumber(ARGV[3])
local member = ARGV[4]

redis.call('ZREMRANGEBYSCORE', KEYS[1], 0, now - windowMs)
local count = redis.call('ZCARD', KEYS[1])

if count < limit then
  redis.call('ZADD', KEYS[1], now, member)
  redis.call('PEXPIRE', KEYS[1], windowMs)
  return {1, limit - count - 1}
end

local oldest = redis.call('ZRANGE', KEYS[1], 0, 0, 'WITHSCORES')
local retryMs = windowMs
if oldest[2] then
  retryMs = math.max(1, tonumber(oldest[2]) + windowMs - now)
end
return {0, retryMs}
