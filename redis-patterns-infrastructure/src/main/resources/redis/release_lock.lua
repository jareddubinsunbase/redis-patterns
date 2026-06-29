-- Atomically release lock only if owner token matches (prevents deleting another node's lock)
if redis.call('get', KEYS[1]) == ARGV[1] then
  return redis.call('del', KEYS[1])
else
  return 0
end
