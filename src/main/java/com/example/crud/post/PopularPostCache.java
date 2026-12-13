package com.example.crud.post;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class PopularPostCache {

	private static final String KEY = "post:popular";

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
		String cached = redisTemplate.opsForValue().get(KEY);
		if (cached != null) {
			return Arrays.asList(objectMapper.readValue(cached, PostResponse[].class));
		}
		List<PostResponse> loaded = loader.get();
		redisTemplate.opsForValue().set(KEY, objectMapper.writeValueAsString(loaded), ttl);
		return loaded;
	}

}
