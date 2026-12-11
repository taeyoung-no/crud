package com.example.crud.post;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
public class PostController {

	private final PostService postService;

	public PostController(PostService postService) {
		this.postService = postService;
	}

	@PostMapping
	public PostResponse create(@AuthenticationPrincipal Long userId, @Valid @RequestBody CreatePostRequest request) {
		return postService.create(userId, request);
	}

	@GetMapping
	public List<PostResponse> getPosts() {
		return postService.getPosts();
	}

	@PostMapping("/{postId}/likes")
	public void like(@AuthenticationPrincipal Long userId, @PathVariable Long postId) {
		postService.like(userId, postId);
	}

	@GetMapping("/{postId}")
	public PostResponse getPost(@PathVariable Long postId) {
		return postService.getPost(postId);
	}

}
