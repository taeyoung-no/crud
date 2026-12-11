package com.example.crud.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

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

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

	@Mock
	private PostRepository postRepository;

	@Mock
	private UserRepository userRepository;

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

		PostResponse response = postService.getPost(1L);

		assertThat(response.title()).isEqualTo("title");
		assertThat(response.author()).isEqualTo(new UserResponse(1L, "username"));
		assertThat(response.imageUrls()).containsExactly("url1");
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
		given(postRepository.findAllByOrderByIdDesc()).willReturn(List.of(
				new Post("title2", "content2", author, List.of()),
				new Post("title1", "content1", author, List.of())));

		List<PostResponse> responses = postService.getPosts();

		assertThat(responses).extracting(PostResponse::title).containsExactly("title2", "title1");
	}

	private static List<String> imageKeysOf(Post post) {
		return post.getImages().stream().map(PostImage::getImageKey).toList();
	}

}
