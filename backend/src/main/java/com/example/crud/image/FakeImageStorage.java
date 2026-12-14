package com.example.crud.image;

import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "image.storage", havingValue = "fake", matchIfMissing = true)
public class FakeImageStorage implements ImageStorage {

	private static final String BASE_URL = "https://fake-bucket.local/";

	@Override
	public String createUploadUrl(String key, String contentType) {
		return BASE_URL + key + "?signature=fake";
	}

	@Override
	public String getUrl(String key) {
		return BASE_URL + key;
	}

	@Override
	public List<String> deleteAll(List<String> keys) {
		return keys;
	}

}
