package com.example.crud.post;

import com.example.crud.global.page.CursorResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
	public CursorResponse<PostResponse> getPosts(
			@RequestParam(required = false) Long cursor,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
		return postService.getPosts(cursor, size);
	}

	@GetMapping("/popular")
	public List<PostResponse> getPopularPosts() {
		return postService.getPopularPosts();
	}

	@PostMapping("/{postId}/likes")
	public void like(@AuthenticationPrincipal Long userId, @PathVariable Long postId) {
		postService.like(userId, postId);
	}

	@GetMapping("/{postId}")
	public PostResponse getPost(@PathVariable Long postId) {
		return postService.getPost(postId);
	}

	@PutMapping("/{postId}")
	public PostResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long postId,
			@Valid @RequestBody UpdatePostRequest request) {
		return postService.update(userId, postId, request);
	}

	@DeleteMapping("/{postId}")
	public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long postId) {
		postService.delete(userId, postId);
	}

}
