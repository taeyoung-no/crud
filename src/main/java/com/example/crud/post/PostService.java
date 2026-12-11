package com.example.crud.post;

import com.example.crud.image.ImageStorage;
import com.example.crud.user.User;
import com.example.crud.user.UserNotFoundException;
import com.example.crud.user.UserRepository;
import com.example.crud.user.UserResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

	private final PostRepository postRepository;
	private final UserRepository userRepository;
	private final ImageStorage imageStorage;

	public PostService(PostRepository postRepository, UserRepository userRepository, ImageStorage imageStorage) {
		this.postRepository = postRepository;
		this.userRepository = userRepository;
		this.imageStorage = imageStorage;
	}

	@Transactional
	public PostResponse create(Long userId, CreatePostRequest request) {
		User author = userRepository.findById(userId)
				.orElseThrow(UserNotFoundException::new);
		List<String> imageKeys = request.imageKeys() == null ? List.of() : request.imageKeys();
		Post post = postRepository.save(new Post(request.title(), request.content(), author, imageKeys));
		return toResponse(post);
	}

	@Transactional(readOnly = true)
	public PostResponse getPost(Long postId) {
		return postRepository.findById(postId)
				.map(this::toResponse)
				.orElseThrow(PostNotFoundException::new);
	}

	@Transactional(readOnly = true)
	public List<PostResponse> getPosts() {
		return postRepository.findAllByOrderByIdDesc().stream()
				.map(this::toResponse)
				.toList();
	}

	private PostResponse toResponse(Post post) {
		List<String> imageUrls = post.getImages().stream()
				.map(image -> imageStorage.getUrl(image.getImageKey()))
				.toList();
		return new PostResponse(post.getId(), post.getTitle(), post.getContent(),
				UserResponse.from(post.getAuthor()), post.getCreatedAt(), imageUrls);
	}

}
