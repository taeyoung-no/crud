package com.example.crud.post;

import com.example.crud.comment.CommentRepository;
import com.example.crud.global.page.CursorResponse;
import com.example.crud.image.Image;
import com.example.crud.image.ImageRepository;
import com.example.crud.image.ImageResponse;
import com.example.crud.image.ImageStorage;
import com.example.crud.image.InvalidImageException;
import com.example.crud.user.User;
import com.example.crud.user.UserNotFoundException;
import com.example.crud.user.UserRepository;
import com.example.crud.user.UserResponse;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class PostService {

	private final PostRepository postRepository;
	private final UserRepository userRepository;
	private final PostLikeRepository postLikeRepository;
	private final CommentRepository commentRepository;
	private final ImageRepository imageRepository;
	private final ImageStorage imageStorage;
	private final Clock clock;
	private final PopularPostCache popularPostCache;
	private final TransactionTemplate transactionTemplate;

	public PostService(PostRepository postRepository, UserRepository userRepository,
			PostLikeRepository postLikeRepository, CommentRepository commentRepository,
			ImageRepository imageRepository, ImageStorage imageStorage, Clock clock,
			PopularPostCache popularPostCache, TransactionTemplate transactionTemplate) {
		this.postRepository = postRepository;
		this.userRepository = userRepository;
		this.postLikeRepository = postLikeRepository;
		this.commentRepository = commentRepository;
		this.imageRepository = imageRepository;
		this.imageStorage = imageStorage;
		this.clock = clock;
		this.popularPostCache = popularPostCache;
		this.transactionTemplate = transactionTemplate;
	}

	@Transactional
	public PostResponse create(Long userId, CreatePostRequest request) {
		User author = userRepository.findById(userId)
				.orElseThrow(UserNotFoundException::new);
		Post post = postRepository.save(new Post(request.title(), request.content(), author));
		if (request.imageKeys() != null) {
			attachImages(userId, post, request.imageKeys().stream().distinct().toList());
		}
		return toResponse(post, imageRepository.findImageKeysByPostId(post.getId()));
	}

	@Transactional
	public PostResponse update(Long userId, Long postId, UpdatePostRequest request) {
		Post post = postRepository.findById(postId)
				.orElseThrow(PostNotFoundException::new);
		if (!post.isWrittenBy(userId)) {
			throw new NotPostAuthorException();
		}
		post.update(request.title(), request.content());
		if (request.imageKeys() != null) {
			replaceImages(userId, post, request.imageKeys().stream().distinct().toList());
		}
		return toResponse(post, imageRepository.findImageKeysByPostId(postId));
	}

	@Transactional
	public void delete(Long userId, Long postId) {
		Post post = postRepository.findById(postId)
				.orElseThrow(PostNotFoundException::new);
		if (!post.isWrittenBy(userId)) {
			throw new NotPostAuthorException();
		}
		imageRepository.detachAllByPostId(postId, LocalDateTime.now(clock));
		commentRepository.deleteAllByPostId(postId);
		postLikeRepository.deleteAllByPostId(postId);
		postRepository.delete(post);
	}

	@Transactional(readOnly = true)
	public PostResponse getPost(Long postId) {
		return postRepository.findById(postId)
				.map(this::toResponse)
				.orElseThrow(PostNotFoundException::new);
	}

	@Transactional(readOnly = true)
	public CursorResponse<PostResponse> getPosts(Long cursor, int size) {
		List<Post> posts = postRepository.findByIdLessThanOrderByIdDesc(
				cursor == null ? Long.MAX_VALUE : cursor, Limit.of(size + 1));
		boolean hasNext = posts.size() > size;
		List<Post> content = hasNext ? posts.subList(0, size) : posts;
		Long nextCursor = hasNext ? content.getLast().getId() : null;
		return new CursorResponse<>(
				content.stream().map(this::toResponse).toList(),
				nextCursor, hasNext);
	}

	public List<PostResponse> getPopularPosts() {
		return popularPostCache.getOrLoad(this::loadPopularPosts);
	}

	private List<PostResponse> loadPopularPosts() {
		return transactionTemplate.execute(status -> {
			LocalDateTime since = LocalDateTime.now(clock).minusDays(1);
			return postRepository.findTop20ByCreatedAtGreaterThanEqualOrderByLikeCountDescIdDesc(since).stream()
					.map(this::toResponse)
					.toList();
		});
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
		postRepository.incrementLikeCount(postId);
		try {
			postLikeRepository.save(new PostLike(post, user));
		} catch (DataIntegrityViolationException e) {
			throw new AlreadyLikedException();
		}
	}

	private void replaceImages(Long userId, Post post, List<String> keys) {
		LocalDateTime now = LocalDateTime.now(clock);
		List<String> currentKeys = imageRepository.findImageKeysByPostId(post.getId());
		if (keys.isEmpty()) {
			imageRepository.detachAllByPostId(post.getId(), now);
		} else {
			imageRepository.detachByPostIdExcept(post.getId(), keys, now);
		}
		attachImages(userId, post, keys.stream().filter(key -> !currentKeys.contains(key)).toList());
	}

	private void attachImages(Long userId, Post post, List<String> keys) {
		if (keys.isEmpty()) {
			return;
		}
		int attached = imageRepository.attach(post, keys, userId, LocalDateTime.now(clock));
		if (attached != keys.size()) {
			throw new InvalidImageException();
		}
	}

	private PostResponse toResponse(Post post) {
		return toResponse(post, post.getImages().stream().map(Image::getImageKey).toList());
	}

	private PostResponse toResponse(Post post, List<String> imageKeys) {
		List<ImageResponse> images = imageKeys.stream()
				.map(key -> new ImageResponse(key, imageStorage.getUrl(key)))
				.toList();
		return new PostResponse(post.getId(), post.getTitle(), post.getContent(),
				UserResponse.from(post.getAuthor()), post.getCreatedAt(), images,
				post.getLikeCount());
	}

}
