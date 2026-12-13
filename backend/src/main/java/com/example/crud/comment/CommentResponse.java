package com.example.crud.comment;

import com.example.crud.user.UserResponse;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CommentResponse(@NotNull Long id, @NotNull String content, @NotNull UserResponse author,
		@NotNull LocalDateTime createdAt) {

	public static CommentResponse from(Comment comment) {
		return new CommentResponse(comment.getId(), comment.getContent(),
				UserResponse.from(comment.getAuthor()), comment.getCreatedAt());
	}

}
