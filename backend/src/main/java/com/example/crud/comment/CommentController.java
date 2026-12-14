package com.example.crud.comment;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

	private final CommentService commentService;

	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	@PostMapping
	public CommentResponse create(@AuthenticationPrincipal Long userId, @PathVariable Long postId,
			@Valid @RequestBody CreateCommentRequest request) {
		return commentService.create(userId, postId, request);
	}

	@GetMapping
	public List<CommentResponse> getComments(@PathVariable Long postId) {
		return commentService.getComments(postId);
	}

	@PutMapping("/{commentId}")
	public CommentResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long postId,
			@PathVariable Long commentId, @Valid @RequestBody UpdateCommentRequest request) {
		return commentService.update(userId, postId, commentId, request);
	}

	@DeleteMapping("/{commentId}")
	public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long postId,
			@PathVariable Long commentId) {
		commentService.delete(userId, postId, commentId);
	}

}
