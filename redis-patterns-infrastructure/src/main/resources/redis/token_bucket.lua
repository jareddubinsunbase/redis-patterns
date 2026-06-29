-- Token bucket: KEYS[1]=key ARGV[1]=capacity ARGV[2]=refill_per_sec ARGV[3]=now_ms ARGV[4]=ttl_sec
local capacity = tonumber(ARGV[1])
local refill = tonumber(ARGV[2])
local now = tonumber(ARGV[3])
local ttl = tonumber(ARGV[4])

local tokens = tonumber(redis.call('HGET', KEYS[1], 'tokens'))
local last = tonumber(redis.call('HGET', KEYS[1], 'last'))

if tokens == nil then
  tokens = capacity
  last = now
else
  local elapsed = math.max(0, now - last) / 1000.0
  tokens = math.min(capacity, tokens + (elapsed * refill))
  last = now
end

if tokens >= 1 then
  tokens = tokens - 1
  redis.call('HSET', KEYS[1], 'tokens', tokens, 'last', last)
  redis.call('EXPIRE', KEYS[1], ttl)
  return {1, math.floor(tokens)}
end

local waitMs = math.ceil((1 - tokens) / refill * 1000)
redis.call('HSET', KEYS[1], 'tokens', tokens, 'last', last)
redis.call('EXPIRE', KEYS[1], ttl)
return {0, waitMs}
