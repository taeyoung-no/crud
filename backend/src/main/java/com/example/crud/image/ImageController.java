package com.example.crud.image;

import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/images")
public class ImageController {

	private final ImageStorage imageStorage;

	public ImageController(ImageStorage imageStorage) {
		this.imageStorage = imageStorage;
	}

	@PostMapping("/upload-url")
	public UploadUrlResponse createUploadUrl(@AuthenticationPrincipal Long userId,
			@Valid @RequestBody UploadUrlRequest request) {
		String key = "posts/" + userId + "/" + UUID.randomUUID();
		return new UploadUrlResponse(key, imageStorage.createUploadUrl(key, request.contentType()));
	}

}
