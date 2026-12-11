package com.example.crud.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreatePostRequest(
		@NotBlank @Size(max = 100) String title,
		@NotBlank String content,
		List<String> imageKeys) {
}
