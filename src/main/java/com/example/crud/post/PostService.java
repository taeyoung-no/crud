package com.example.crud.post;

import com.example.crud.global.page.PageResponse;
import com.example.crud.image.ImageStorage;
import com.example.crud.user.User;
import com.example.crud.user.UserNotFoundException;
import com.example.crud.user.UserRepository;
import com.example.crud.user.UserResponse;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

	private final PostRepository postRepository;
	private final UserRepository userRepository;
	private final PostLikeRepository postLikeRepository;
	private final ImageStorage imageStorage;

	public PostService(PostRepository postRepository, UserRepository userRepository,
			PostLikeRepository postLikeRepository, ImageStorage imageStorage) {
		this.postRepository = postRepository;
		this.userRepository = userRepository;
		this.postLikeRepository = postLikeRepository;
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
	public PageResponse<PostResponse> getPosts(int page, int size) {
		return PageResponse.of(postRepository.findAllByOrderByIdDesc(PageRequest.of(page, size)), this::toResponse);
	}

	@Transactional
	public void like(Long userId, Long postId) {
		Post post = postRepository.findById(postId)
				.orElseThrow(PostNotFoundException::new);
		User user = userRepository.findById(userId)
				.orElseThrow(UserNotFoundException::new);
		if (postLikeRepository.existsByPostIdAndUserId(postId, userId)) {
			throw new AlreadyLikedException();
		}
		try {
			postLikeRepository.save(new PostLike(post, user));
		} catch (DataIntegrityViolationException e) {
			throw new AlreadyLikedException();
		}
	}

	private PostResponse toResponse(Post post) {
		List<String> imageUrls = post.getImages().stream()
				.map(image -> imageStorage.getUrl(image.getImageKey()))
				.toList();
		return new PostResponse(post.getId(), post.getTitle(), post.getContent(),
				UserResponse.from(post.getAuthor()), post.getCreatedAt(), imageUrls,
				postLikeRepository.countByPostId(post.getId()));
	}

}
