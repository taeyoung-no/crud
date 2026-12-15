package com.example.crud.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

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
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

	@Mock
	private PostRepository postRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private PostLikeRepository postLikeRepository;

	@Mock
	private CommentRepository commentRepository;

	@Mock
	private ImageRepository imageRepository;

	@Mock
	private ImageStorage imageStorage;

	@Mock
	private PopularPostCache popularPostCache;

	@Mock
	private PlatformTransactionManager transactionManager;

	private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 12, 12, 0);
	private static final Clock CLOCK = Clock.fixed(NOW.atZone(ZoneId.systemDefault()).toInstant(),
			ZoneId.systemDefault());

	private PostService postService;

	private final User author = new User(1L, "username", "encoded");

	@BeforeEach
	void setUp() {
		postService = new PostService(postRepository, userRepository, postLikeRepository, commentRepository, imageRepository, imageStorage, CLOCK,
				popularPostCache, new TransactionTemplate(transactionManager));
	}

	@Test
	@DisplayName("게시글 작성 성공")
	void create() {
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(postRepository.save(any())).willAnswer(returnsFirstArg());
		given(imageRepository.attach(any(Post.class), eq(List.of("key1", "key2")), eq(1L), eq(NOW))).willReturn(2);
		given(imageRepository.findImageKeysByPostId(null)).willReturn(List.of("key1", "key2"));
		given(imageStorage.getUrl("key1")).willReturn("url1");
		given(imageStorage.getUrl("key2")).willReturn("url2");

		PostResponse response = postService.create(1L, new CreatePostRequest("title", "content", List.of("key1", "key2")));

		assertThat(response.title()).isEqualTo("title");
		assertThat(response.content()).isEqualTo("content");
		assertThat(response.author()).isEqualTo(new UserResponse(1L, "username"));
		assertThat(response.createdAt()).isNotNull();
		assertThat(response.images()).containsExactly(new ImageResponse("key1", "url1"), new ImageResponse("key2", "url2"));
	}

	@Test
	@DisplayName("중복 key 처리")
	void createWithDuplicateImages() {
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(postRepository.save(any())).willAnswer(returnsFirstArg());
		given(imageRepository.attach(any(Post.class), eq(List.of("key1", "key2")), eq(1L), eq(NOW))).willReturn(2);

		postService.create(1L, new CreatePostRequest("title", "content", List.of("key1", "key1", "key2")));

		verify(imageRepository).attach(any(Post.class), eq(List.of("key1", "key2")), eq(1L), eq(NOW));
	}

	@Test
	@DisplayName("게시글 작성 실패 (쓸 수 없는 사진)")
	void createWithInvalidImage() {
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(postRepository.save(any())).willAnswer(returnsFirstArg());
		given(imageRepository.attach(any(Post.class), eq(List.of("key1", "other")), eq(1L), eq(NOW))).willReturn(1);

		assertThatThrownBy(() -> postService.create(1L, new CreatePostRequest("title", "content", List.of("key1", "other"))))
				.isInstanceOf(InvalidImageException.class);
	}

	@Test
	@DisplayName("사진 없이 게시글 작성")
	void createWithoutImages() {
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(postRepository.save(any())).willAnswer(returnsFirstArg());

		PostResponse response = postService.create(1L, new CreatePostRequest("title", "content", null));

		assertThat(response.images()).isEmpty();
		verify(imageRepository, never()).attach(any(), any(), any(), any());
	}

	@Test
	@DisplayName("게시글 작성 실패 (회원 없음)")
	void createWithUnknownUser() {
		assertThatThrownBy(() -> postService.create(1L, new CreatePostRequest("title", "content", null)))
				.isInstanceOf(UserNotFoundException.class);
		verify(postRepository, never()).save(any());
	}

	@Test
	@DisplayName("게시글 조회 성공")
	void getPost() {
		Post post = new Post("title", "content", author);
		ReflectionTestUtils.setField(post, "likeCount", 3L);
		ReflectionTestUtils.setField(post, "images", List.of(new Image("key1", 1L, NOW)));
		given(postRepository.findById(1L)).willReturn(Optional.of(post));
		given(imageStorage.getUrl("key1")).willReturn("url1");

		PostResponse response = postService.getPost(1L);

		assertThat(response.title()).isEqualTo("title");
		assertThat(response.author()).isEqualTo(new UserResponse(1L, "username"));
		assertThat(response.images()).containsExactly(new ImageResponse("key1", "url1"));
		assertThat(response.likeCount()).isEqualTo(3L);
	}

	@Test
	@DisplayName("게시글 조회 실패")
	void getPostNotFound() {
		assertThatThrownBy(() -> postService.getPost(1L))
				.isInstanceOf(PostNotFoundException.class);
	}

	@Test
	@DisplayName("게시글 목록 첫 페이지 (다음 페이지 있음)")
	void getPosts() {
		given(postRepository.findByIdLessThanOrderByIdDesc(Long.MAX_VALUE, Limit.of(3)))
				.willReturn(List.of(postWithId(5L, 2L), postWithId(4L), postWithId(3L)));

		CursorResponse<PostResponse> response = postService.getPosts(null, 2);

		assertThat(response.content()).extracting(PostResponse::id).containsExactly(5L, 4L);
		assertThat(response.content()).extracting(PostResponse::likeCount).containsExactly(2L, 0L);
		assertThat(response.nextCursor()).isEqualTo(4L);
		assertThat(response.hasNext()).isTrue();
	}

	@Test
	@DisplayName("게시글 목록 마지막 페이지 (다음 페이지 없음)")
	void getPostsLastPage() {
		given(postRepository.findByIdLessThanOrderByIdDesc(3L, Limit.of(3)))
				.willReturn(List.of(postWithId(2L), postWithId(1L)));

		CursorResponse<PostResponse> response = postService.getPosts(3L, 2);

		assertThat(response.content()).extracting(PostResponse::id).containsExactly(2L, 1L);
		assertThat(response.nextCursor()).isNull();
		assertThat(response.hasNext()).isFalse();
	}

	@Test
	@DisplayName("인기순 조회")
	void getPopularPosts() {
		given(popularPostCache.getOrLoad(any())).willAnswer(invocation -> {
			Supplier<List<PostResponse>> loader = invocation.getArgument(0);
			return loader.get();
		});
		given(postRepository.findTop20ByCreatedAtGreaterThanEqualOrderByLikeCountDescIdDesc(NOW.minusDays(1)))
				.willReturn(List.of(postWithId(3L, 10L), postWithId(7L, 5L), postWithId(9L)));

		List<PostResponse> response = postService.getPopularPosts();

		assertThat(response).extracting(PostResponse::id).containsExactly(3L, 7L, 9L);
		assertThat(response).extracting(PostResponse::likeCount).containsExactly(10L, 5L, 0L);
	}

	@Test
	@DisplayName("좋아요 성공")
	void like() {
		Post post = new Post("title", "content", author);
		given(postRepository.findById(1L)).willReturn(Optional.of(post));
		given(userRepository.findById(1L)).willReturn(Optional.of(author));

		postService.like(1L, 1L);

		verify(postRepository).incrementLikeCount(1L);
		verify(postLikeRepository).save(any(PostLike.class));
	}

	@Test
	@DisplayName("좋아요 중복")
	void likeTwice() {
		Post post = new Post("title", "content", author);
		given(postRepository.findById(1L)).willReturn(Optional.of(post));
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(postLikeRepository.existsByPostIdAndUserId(1L, 1L)).willReturn(true);

		assertThatThrownBy(() -> postService.like(1L, 1L))
				.isInstanceOf(AlreadyLikedException.class);
		verify(postLikeRepository, never()).save(any());
		verify(postRepository, never()).incrementLikeCount(any());
	}

	@Test
	@DisplayName("좋아요 중복 (unique 제약 위반)")
	void likeConcurrently() {
		Post post = new Post("title", "content", author);
		given(postRepository.findById(1L)).willReturn(Optional.of(post));
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(postLikeRepository.save(any())).willThrow(new DataIntegrityViolationException("unique"));

		assertThatThrownBy(() -> postService.like(1L, 1L))
				.isInstanceOf(AlreadyLikedException.class);
		assertThat(post.getLikeCount()).isZero();
	}

	@Test
	@DisplayName("좋아요 실패 (게시글 없음)")
	void likeUnknownPost() {
		assertThatThrownBy(() -> postService.like(1L, 1L))
				.isInstanceOf(PostNotFoundException.class);
		verify(postLikeRepository, never()).save(any());
	}

	@Test
	@DisplayName("좋아요 실패 (회원 없음)")
	void likeWithUnknownUser() {
		given(postRepository.findById(1L)).willReturn(Optional.of(new Post("title", "content", author)));

		assertThatThrownBy(() -> postService.like(1L, 1L))
				.isInstanceOf(UserNotFoundException.class);
		verify(postLikeRepository, never()).save(any());
	}

	@Test
	@DisplayName("게시글 수정 성공")
	void update() {
		Post post = new Post("title", "content", author);
		given(postRepository.findById(1L)).willReturn(Optional.of(post));

		PostResponse response = postService.update(1L, 1L, new UpdatePostRequest("new title", "new content", null));

		assertThat(response.title()).isEqualTo("new title");
		assertThat(response.content()).isEqualTo("new content");
		assertThat(post.getTitle()).isEqualTo("new title");
		assertThat(post.getContent()).isEqualTo("new content");
		verify(imageRepository, never()).detachAllByPostId(any(), any());
		verify(imageRepository, never()).detachByPostIdExcept(any(), any(), any());
		verify(imageRepository, never()).attach(any(), any(), any(), any());
	}

	@Test
	@DisplayName("사진 수정")
	void updateImages() {
		Post post = postWithId(1L);
		given(postRepository.findById(1L)).willReturn(Optional.of(post));
		given(imageRepository.findImageKeysByPostId(1L))
				.willReturn(List.of("key1", "key2"), List.of("key2", "key3"));
		given(imageRepository.attach(post, List.of("key3"), 1L, NOW)).willReturn(1);
		given(imageStorage.getUrl("key2")).willReturn("url2");
		given(imageStorage.getUrl("key3")).willReturn("url3");

		PostResponse response = postService.update(1L, 1L,
				new UpdatePostRequest("title", "content", List.of("key2", "key3")));

		verify(imageRepository).detachByPostIdExcept(1L, List.of("key2", "key3"), NOW);
		verify(imageRepository, never()).detachAllByPostId(any(), any());
		assertThat(response.images()).containsExactly(new ImageResponse("key2", "url2"), new ImageResponse("key3", "url3"));
	}

	@Test
	@DisplayName("사진 전부 삭제")
	void updateRemovingAllImages() {
		Post post = postWithId(1L);
		given(postRepository.findById(1L)).willReturn(Optional.of(post));
		given(imageRepository.findImageKeysByPostId(1L)).willReturn(List.of("key1"), List.of());

		PostResponse response = postService.update(1L, 1L, new UpdatePostRequest("title", "content", List.of()));

		verify(imageRepository).detachAllByPostId(1L, NOW);
		verify(imageRepository, never()).detachByPostIdExcept(any(), any(), any());
		verify(imageRepository, never()).attach(any(), any(), any(), any());
		assertThat(response.images()).isEmpty();
	}

	@Test
	@DisplayName("게시글 수정 실패 (쓸 수 없는 사진)")
	void updateWithInvalidImage() {
		Post post = postWithId(1L);
		given(postRepository.findById(1L)).willReturn(Optional.of(post));
		given(imageRepository.attach(post, List.of("other"), 1L, NOW)).willReturn(0);

		assertThatThrownBy(() -> postService.update(1L, 1L, new UpdatePostRequest("title", "content", List.of("other"))))
				.isInstanceOf(InvalidImageException.class);
	}

	@Test
	@DisplayName("게시글 수정 실패 (작성자 아님)")
	void updateByOtherUser() {
		Post post = new Post("title", "content", author);
		given(postRepository.findById(1L)).willReturn(Optional.of(post));

		assertThatThrownBy(() -> postService.update(2L, 1L, new UpdatePostRequest("new title", "new content", null)))
				.isInstanceOf(NotPostAuthorException.class);
		assertThat(post.getTitle()).isEqualTo("title");
		assertThat(post.getContent()).isEqualTo("content");
	}

	@Test
	@DisplayName("게시글 수정 실패 (게시글 없음)")
	void updateUnknownPost() {
		assertThatThrownBy(() -> postService.update(1L, 1L, new UpdatePostRequest("new title", "new content", null)))
				.isInstanceOf(PostNotFoundException.class);
	}

	@Test
	@DisplayName("게시글 삭제 성공 (사진은 떼고 댓글, 좋아요는 삭제)")
	void delete() {
		Post post = new Post("title", "content", author);
		given(postRepository.findById(1L)).willReturn(Optional.of(post));

		postService.delete(1L, 1L);

		verify(imageRepository).detachAllByPostId(1L, NOW);
		verify(commentRepository).deleteAllByPostId(1L);
		verify(postLikeRepository).deleteAllByPostId(1L);
		verify(postRepository).delete(post);
	}

	@Test
	@DisplayName("게시글 삭제 실패 (작성자 아님)")
	void deleteByOtherUser() {
		Post post = new Post("title", "content", author);
		given(postRepository.findById(1L)).willReturn(Optional.of(post));

		assertThatThrownBy(() -> postService.delete(2L, 1L))
				.isInstanceOf(NotPostAuthorException.class);
		verify(imageRepository, never()).detachAllByPostId(any(), any());
		verify(commentRepository, never()).deleteAllByPostId(any());
		verify(postLikeRepository, never()).deleteAllByPostId(any());
		verify(postRepository, never()).delete(any());
	}

	@Test
	@DisplayName("게시글 삭제 실패 (게시글 없음)")
	void deleteUnknownPost() {
		assertThatThrownBy(() -> postService.delete(1L, 1L))
				.isInstanceOf(PostNotFoundException.class);
		verify(postRepository, never()).delete(any());
	}

	private Post postWithId(Long id) {
		return postWithId(id, 0L);
	}

	private Post postWithId(Long id, long likeCount) {
		Post post = new Post("title" + id, "content" + id, author);
		ReflectionTestUtils.setField(post, "id", id);
		ReflectionTestUtils.setField(post, "likeCount", likeCount);
		return post;
	}

}
