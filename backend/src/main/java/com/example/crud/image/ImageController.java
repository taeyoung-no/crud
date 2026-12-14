package com.example.crud.image;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/images")
public class ImageController {

	private final ImageService imageService;

	public ImageController(ImageService imageService) {
		this.imageService = imageService;
	}

	@PostMapping("/upload-url")
	public UploadUrlResponse createUploadUrl(@AuthenticationPrincipal Long userId,
			@Valid @RequestBody UploadUrlRequest request) {
		return imageService.createUploadUrl(userId, request.contentType());
	}

}
