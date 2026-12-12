package com.example.crud.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.crud.global.page.PageResponse;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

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
	@DisplayName("게시글 목록 조회")
	void getPosts() {
		given(postRepository.findAllByOrderByIdDesc(PageRequest.of(1, 2))).willReturn(new PageImpl<>(List.of(
				new Post("title2", "content2", author, List.of()),
				new Post("title1", "content1", author, List.of())), PageRequest.of(1, 2), 4));

		PageResponse<PostResponse> response = postService.getPosts(1, 2);

		assertThat(response.content()).extracting(PostResponse::title).containsExactly("title2", "title1");
		assertThat(response.page()).isEqualTo(1);
		assertThat(response.size()).isEqualTo(2);
		assertThat(response.totalElements()).isEqualTo(4);
		assertThat(response.totalPages()).isEqualTo(2);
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

	private static List<String> imageKeysOf(Post post) {
		return post.getImages().stream().map(PostImage::getImageKey).toList();
	}

}
