package com.example.crud.post;

import com.example.crud.image.ImageResponse;
import com.example.crud.user.UserResponse;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public record PostResponse(
		@NotNull Long id,
		@NotNull String title,
		@NotNull String content,
		@NotNull UserResponse author,
		@NotNull LocalDateTime createdAt,
		@NotNull List<ImageResponse> images,
		@NotNull long likeCount) {
}
