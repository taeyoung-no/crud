package com.example.crud.post;

import com.example.crud.user.UserResponse;
import java.time.LocalDateTime;
import java.util.List;

public record PostResponse(
		Long id,
		String title,
		String content,
		UserResponse author,
		LocalDateTime createdAt,
		List<String> imageUrls,
		long likeCount) {
}
