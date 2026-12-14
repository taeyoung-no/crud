package com.example.crud.image;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ImageService {

	private final ImageRepository imageRepository;
	private final ImageStorage imageStorage;
	private final Clock clock;

	public ImageService(ImageRepository imageRepository, ImageStorage imageStorage, Clock clock) {
		this.imageRepository = imageRepository;
		this.imageStorage = imageStorage;
		this.clock = clock;
	}

	@Transactional
	public UploadUrlResponse createUploadUrl(Long userId, String contentType) {
		String key = "posts/" + userId + "/" + UUID.randomUUID();
		imageRepository.save(new Image(key, userId, LocalDateTime.now(clock)));
		return new UploadUrlResponse(key, imageStorage.createUploadUrl(key, contentType));
	}

}
