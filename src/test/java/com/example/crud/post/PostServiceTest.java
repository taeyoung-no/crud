package com.example.crud.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.crud.global.page.CursorResponse;
import com.example.crud.image.ImageStorage;
import com.example.crud.user.User;
import com.example.crud.user.UserNotFoundException;
import com.example.crud.user.UserRepository;
import com.example.crud.user.UserResponse;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

	@Mock
	private PostRepository postRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private PostLikeRepository postLikeRepository;

	@Mock
	private ImageStorage imageStorage;

	@InjectMocks
	private PostService postService;

	private final User author = new User(1L, "username", "encoded");

	@Test
	@DisplayName("게시글 작성 성공")
	void create() {
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(postRepository.save(any())).willAnswer(returnsFirstArg());
		given(imageStorage.getUrl("key1")).willReturn("url1");
		given(imageStorage.getUrl("key2")).willReturn("url2");

		PostResponse response = postService.create(1L, new CreatePostRequest("title", "content", List.of("key1", "key2")));

		assertThat(response.title()).isEqualTo("title");
		assertThat(response.content()).isEqualTo("content");
		assertThat(response.author()).isEqualTo(new UserResponse(1L, "username"));
		assertThat(response.createdAt()).isNotNull();
		assertThat(response.imageUrls()).containsExactly("url1", "url2");
		verify(postRepository).save(argThat(post -> imageKeysOf(post).equals(List.of("key1", "key2"))));
	}

	@Test
	@DisplayName("사진 없이 게시글 작성")
	void createWithoutImages() {
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(postRepository.save(any())).willAnswer(returnsFirstArg());

		PostResponse response = postService.create(1L, new CreatePostRequest("title", "content", null));

		assertThat(response.imageUrls()).isEmpty();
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
		given(postRepository.findById(1L)).willReturn(Optional.of(new Post("title", "content", author, List.of("key1"))));
		given(imageStorage.getUrl("key1")).willReturn("url1");
		given(postLikeRepository.countByPostId(any())).willReturn(3L);

		PostResponse response = postService.getPost(1L);

		assertThat(response.title()).isEqualTo("title");
		assertThat(response.author()).isEqualTo(new UserResponse(1L, "username"));
		assertThat(response.imageUrls()).containsExactly("url1");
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
				.willReturn(List.of(postWithId(5L), postWithId(4L), postWithId(3L)));
		given(postLikeRepository.countByPostIds(List.of(5L, 4L))).willReturn(List.of(new PostLikeCount(5L, 2L)));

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
	@DisplayName("좋아요 성공")
	void like() {
		given(postRepository.findById(1L)).willReturn(Optional.of(new Post("title", "content", author, List.of())));
		given(userRepository.findById(1L)).willReturn(Optional.of(author));

		postService.like(1L, 1L);

		verify(postLikeRepository).save(any(PostLike.class));
	}

	@Test
	@DisplayName("좋아요 중복")
	void likeTwice() {
		given(postRepository.findById(1L)).willReturn(Optional.of(new Post("title", "content", author, List.of())));
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(postLikeRepository.existsByPostIdAndUserId(1L, 1L)).willReturn(true);

		assertThatThrownBy(() -> postService.like(1L, 1L))
				.isInstanceOf(AlreadyLikedException.class);
		verify(postLikeRepository, never()).save(any());
	}

	@Test
	@DisplayName("좋아요 중복 (unique 제약 위반)")
	void likeConcurrently() {
		given(postRepository.findById(1L)).willReturn(Optional.of(new Post("title", "content", author, List.of())));
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(postLikeRepository.save(any())).willThrow(new DataIntegrityViolationException("unique"));

		assertThatThrownBy(() -> postService.like(1L, 1L))
				.isInstanceOf(AlreadyLikedException.class);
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
		given(postRepository.findById(1L)).willReturn(Optional.of(new Post("title", "content", author, List.of())));

		assertThatThrownBy(() -> postService.like(1L, 1L))
				.isInstanceOf(UserNotFoundException.class);
		verify(postLikeRepository, never()).save(any());
	}

	private Post postWithId(Long id) {
		Post post = new Post("title" + id, "content" + id, author, List.of());
		ReflectionTestUtils.setField(post, "id", id);
		return post;
	}

	private static List<String> imageKeysOf(Post post) {
		return post.getImages().stream().map(PostImage::getImageKey).toList();
	}

}
