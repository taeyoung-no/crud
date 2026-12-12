package com.example.crud.post;

import com.example.crud.global.page.PageResponse;
import com.example.crud.image.ImageStorage;
import com.example.crud.user.User;
import com.example.crud.user.UserNotFoundException;
import com.example.crud.user.UserRepository;
import com.example.crud.user.UserResponse;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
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
		return toResponse(post, postLikeRepository.countByPostId(post.getId()));
	}

	@Transactional(readOnly = true)
	public PostResponse getPost(Long postId) {
		return postRepository.findById(postId)
				.map(post -> toResponse(post, postLikeRepository.countByPostId(post.getId())))
				.orElseThrow(PostNotFoundException::new);
	}

	@Transactional(readOnly = true)
	public PageResponse<PostResponse> getPosts(int page, int size) {
		Page<Post> posts = postRepository.findAllByOrderByIdDesc(PageRequest.of(page, size));
		List<Long> postIds = posts.map(Post::getId).getContent();
		Map<Long, Long> likeCounts = postLikeRepository.countByPostIds(postIds).stream()
				.collect(Collectors.toMap(PostLikeCount::postId, PostLikeCount::count));
		return PageResponse.of(posts, post -> toResponse(post, likeCounts.getOrDefault(post.getId(), 0L)));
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

	private PostResponse toResponse(Post post, long likeCount) {
		List<String> imageUrls = post.getImages().stream()
				.map(image -> imageStorage.getUrl(image.getImageKey()))
				.toList();
		return new PostResponse(post.getId(), post.getTitle(), post.getContent(),
				UserResponse.from(post.getAuthor()), post.getCreatedAt(), imageUrls,
				likeCount);
	}

}
