package com.example.crud.image;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UploadUrlRequest(
		@NotBlank @Pattern(regexp = "image/(jpeg|png|webp)", message = "jpeg, png, webp만 받음") String contentType) {
}
