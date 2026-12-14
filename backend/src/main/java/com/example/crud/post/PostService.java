package com.example.crud.post;

import com.example.crud.comment.CommentRepository;
import com.example.crud.global.page.CursorResponse;
import com.example.crud.image.ImageStorage;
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
	private final ImageStorage imageStorage;
	private final Clock clock;
	private final PopularPostCache popularPostCache;
	private final TransactionTemplate transactionTemplate;

	public PostService(PostRepository postRepository, UserRepository userRepository,
			PostLikeRepository postLikeRepository, CommentRepository commentRepository, ImageStorage imageStorage, Clock clock,
			PopularPostCache popularPostCache, TransactionTemplate transactionTemplate) {
		this.postRepository = postRepository;
		this.userRepository = userRepository;
		this.postLikeRepository = postLikeRepository;
		this.commentRepository = commentRepository;
		this.imageStorage = imageStorage;
		this.clock = clock;
		this.popularPostCache = popularPostCache;
		this.transactionTemplate = transactionTemplate;
	}

	@Transactional
	public PostResponse create(Long userId, CreatePostRequest request) {
		User author = userRepository.findById(userId)
				.orElseThrow(UserNotFoundException::new);
		List<String> imageKeys = request.imageKeys() == null ? List.of() : request.imageKeys();
		Post post = postRepository.save(new Post(request.title(), request.content(), author, imageKeys));
		return toResponse(post);
	}

	@Transactional
	public PostResponse update(Long userId, Long postId, UpdatePostRequest request) {
		Post post = postRepository.findById(postId)
				.orElseThrow(PostNotFoundException::new);
		if (!post.isWrittenBy(userId)) {
			throw new NotPostAuthorException();
		}
		post.update(request.title(), request.content());
		return toResponse(post);
	}

	@Transactional
	public void delete(Long userId, Long postId) {
		Post post = postRepository.findById(postId)
				.orElseThrow(PostNotFoundException::new);
		if (!post.isWrittenBy(userId)) {
			throw new NotPostAuthorException();
		}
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

	private PostResponse toResponse(Post post) {
		List<String> imageUrls = post.getImages().stream()
				.map(image -> imageStorage.getUrl(image.getImageKey()))
				.toList();
		return new PostResponse(post.getId(), post.getTitle(), post.getContent(),
				UserResponse.from(post.getAuthor()), post.getCreatedAt(), imageUrls,
				post.getLikeCount());
	}

}
