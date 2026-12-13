package com.example.crud.post;

import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class PopularPostCache {

	private static final String KEY = "post:popular";
	private static final String FRESH_KEY = "post:popular:fresh";
	private static final String LOCK_KEY = "post:popular:lock";
	private static final Duration LOCK_TTL = Duration.ofSeconds(3);
	private static final long RETRY_INTERVAL_MS = 20;
	private static final int MAX_RETRIES = 150;

	// 캐시가 비어 있으면 락을 잡고 LOAD, 못 잡으면 WAIT.
	// 캐시가 최신이면 HIT, 오래됐으면 락을 잡은 요청 하나만 REFRESH, 나머지는 HIT.
	@SuppressWarnings("rawtypes")
	private static final RedisScript<List> GET_OR_LOCK = RedisScript.of("""
			local cached = redis.call('GET', KEYS[1])
			if not cached then
				if redis.call('SET', KEYS[3], ARGV[1], 'NX', 'PX', ARGV[2]) then return {'LOAD'} end
				return {'WAIT'}
			end
			if redis.call('EXISTS', KEYS[2]) == 1 then return {'HIT', cached} end
			if redis.call('SET', KEYS[3], ARGV[1], 'NX', 'PX', ARGV[2]) then return {'REFRESH', cached} end
			return {'HIT', cached}
			""", List.class);

	// 내가 잡은 락만 해제함.
	private static final RedisScript<Long> UNLOCK = RedisScript.of("""
			if redis.call('GET', KEYS[1]) == ARGV[1] then return redis.call('DEL', KEYS[1]) end
			return 0
			""", Long.class);

	private final ExecutorService refreshExecutor = Executors.newSingleThreadExecutor();

	private final StringRedisTemplate redisTemplate;
	private final ObjectMapper objectMapper;
	private final Duration ttl;
	private final Duration fresh;

	public PopularPostCache(StringRedisTemplate redisTemplate, ObjectMapper objectMapper,
			@Value("${cache.popular.ttl-ms}") long ttlMs, @Value("${cache.popular.fresh-ms}") long freshMs) {
		this.redisTemplate = redisTemplate;
		this.objectMapper = objectMapper;
		this.ttl = Duration.ofMillis(ttlMs);
		this.fresh = Duration.ofMillis(freshMs);
	}

	public List<PostResponse> getOrLoad(Supplier<List<PostResponse>> loader) {
		String token = UUID.randomUUID().toString();
		for (int i = 0; i < MAX_RETRIES; i++) {
			List<?> result = redisTemplate.execute(GET_OR_LOCK, List.of(KEY, FRESH_KEY, LOCK_KEY), token,
					String.valueOf(LOCK_TTL.toMillis()));
			String status = (String) result.get(0);
			if (status.equals("LOAD")) {
				return load(loader, token);
			}
			if (status.equals("WAIT")) {
				sleep();
				continue;
			}
			if (status.equals("REFRESH")) {
				refreshExecutor.execute(() -> refresh(loader, token));
			}
			return Arrays.asList(objectMapper.readValue((String) result.get(1), PostResponse[].class));
		}
		throw new IllegalStateException("뭔가 잘못됨.");
	}

	@PreDestroy
	public void shutdown() {
		refreshExecutor.shutdown();
	}

	private List<PostResponse> load(Supplier<List<PostResponse>> loader, String token) {
		try {
			List<PostResponse> loaded = loader.get();
			redisTemplate.opsForValue().set(KEY, objectMapper.writeValueAsString(loaded), ttl);
			redisTemplate.opsForValue().set(FRESH_KEY, "1", fresh);
			return loaded;
		} finally {
			redisTemplate.execute(UNLOCK, List.of(LOCK_KEY), token);
		}
	}

	private void refresh(Supplier<List<PostResponse>> loader, String token) {
		try {
			load(loader, token);
		} catch (RuntimeException e) {
            // TODO: 로그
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
