package com.example.crud.post;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class PopularPostCache {

	private static final String KEY = "post:popular";
	private static final String LOCK_KEY = "post:popular:lock";
	private static final Duration LOCK_TTL = Duration.ofSeconds(3);
	private static final long RETRY_INTERVAL_MS = 20;
	private static final int MAX_RETRIES = 150;

	// 캐시가 있으면 캐시 값, 없으면 락을 잡고 LOAD, 못 잡으면 WAIT 반환.
	private static final RedisScript<String> GET_OR_LOCK = RedisScript.of("""
			local cached = redis.call('GET', KEYS[1])
			if cached then return cached end
			if redis.call('SET', KEYS[2], ARGV[1], 'NX', 'PX', ARGV[2]) then return 'LOAD' end
			return 'WAIT'
			""", String.class);

	// 내가 잡은 락만 해제함.
	private static final RedisScript<Long> UNLOCK = RedisScript.of("""
			if redis.call('GET', KEYS[1]) == ARGV[1] then return redis.call('DEL', KEYS[1]) end
			return 0
			""", Long.class);

	private final StringRedisTemplate redisTemplate;
	private final ObjectMapper objectMapper;
	private final Duration ttl;

	public PopularPostCache(StringRedisTemplate redisTemplate, ObjectMapper objectMapper,
			@Value("${cache.popular.ttl-ms}") long ttlMs) {
		this.redisTemplate = redisTemplate;
		this.objectMapper = objectMapper;
		this.ttl = Duration.ofMillis(ttlMs);
	}

	public List<PostResponse> getOrLoad(Supplier<List<PostResponse>> loader) {
		String token = UUID.randomUUID().toString();
		for (int i = 0; i < MAX_RETRIES; i++) {
			String result = redisTemplate.execute(GET_OR_LOCK, List.of(KEY, LOCK_KEY), token,
					String.valueOf(LOCK_TTL.toMillis()));
			if (result.equals("LOAD")) {
				return load(loader, token);
			}
			if (!result.equals("WAIT")) {
				return Arrays.asList(objectMapper.readValue(result, PostResponse[].class));
			}
			sleep();
		}
		throw new IllegalStateException("뭔가 잘못됨.");
	}

	private List<PostResponse> load(Supplier<List<PostResponse>> loader, String token) {
		try {
			List<PostResponse> loaded = loader.get();
			redisTemplate.opsForValue().set(KEY, objectMapper.writeValueAsString(loaded), ttl);
			return loaded;
		} finally {
			redisTemplate.execute(UNLOCK, List.of(LOCK_KEY), token);
		}
	}

	private void sleep() {
		try {
			Thread.sleep(RETRY_INTERVAL_MS);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException(e);
		}
	}

}
