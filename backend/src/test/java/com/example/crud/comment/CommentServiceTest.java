package com.example.crud.comment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.crud.post.Post;
import com.example.crud.post.PostNotFoundException;
import com.example.crud.post.PostRepository;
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
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

	@Mock
	private CommentRepository commentRepository;

	@Mock
	private PostRepository postRepository;

	@Mock
	private UserRepository userRepository;

	@InjectMocks
	private CommentService commentService;

	private final User author = new User(1L, "username", "encoded");
	private final Post post = new Post("title", "content", author, List.of());
	private final Comment comment = new Comment(post, author, "comment");

	@Test
	@DisplayName("댓글 작성 성공")
	void create() {
		given(postRepository.findById(2L)).willReturn(Optional.of(post));
		given(userRepository.findById(1L)).willReturn(Optional.of(author));
		given(commentRepository.save(any())).willAnswer(returnsFirstArg());

		CommentResponse response = commentService.create(1L, 2L, new CreateCommentRequest("comment"));

		assertThat(response.content()).isEqualTo("comment");
		assertThat(response.author()).isEqualTo(new UserResponse(1L, "username"));
		assertThat(response.createdAt()).isNotNull();
	}

	@Test
	@DisplayName("댓글 작성 실패 (게시글 없음)")
	void createOnUnknownPost() {
		assertThatThrownBy(() -> commentService.create(1L, 2L, new CreateCommentRequest("comment")))
				.isInstanceOf(PostNotFoundException.class);
		verify(commentRepository, never()).save(any());
	}

	@Test
	@DisplayName("댓글 작성 실패 (회원 없음)")
	void createWithUnknownUser() {
		given(postRepository.findById(2L)).willReturn(Optional.of(post));

		assertThatThrownBy(() -> commentService.create(1L, 2L, new CreateCommentRequest("comment")))
				.isInstanceOf(UserNotFoundException.class);
		verify(commentRepository, never()).save(any());
	}

	@Test
	@DisplayName("댓글 조회 성공")
	void getComments() {
		given(postRepository.existsById(2L)).willReturn(true);
		given(commentRepository.findAllByPostIdOrderByIdAsc(2L)).willReturn(List.of(
				new Comment(post, author, "comment1"),
				new Comment(post, author, "comment2")));

		List<CommentResponse> responses = commentService.getComments(2L);

		assertThat(responses).extracting(CommentResponse::content).containsExactly("comment1", "comment2");
	}

	@Test
	@DisplayName("댓글 조회 실패 (게시글 없음)")
	void getCommentsOfUnknownPost() {
		assertThatThrownBy(() -> commentService.getComments(2L))
				.isInstanceOf(PostNotFoundException.class);
		verify(commentRepository, never()).findAllByPostIdOrderByIdAsc(anyLong());
	}

	@Test
	@DisplayName("댓글 수정 성공")
	void update() {
		ReflectionTestUtils.setField(post, "id", 2L);
		given(commentRepository.findById(3L)).willReturn(Optional.of(comment));

		CommentResponse response = commentService.update(1L, 2L, 3L, new UpdateCommentRequest("new comment"));

		assertThat(response.content()).isEqualTo("new comment");
		assertThat(comment.getContent()).isEqualTo("new comment");
	}

	@Test
	@DisplayName("댓글 수정 실패 (작성자 아님)")
	void updateByOtherUser() {
		ReflectionTestUtils.setField(post, "id", 2L);
		given(commentRepository.findById(3L)).willReturn(Optional.of(comment));

		assertThatThrownBy(() -> commentService.update(9L, 2L, 3L, new UpdateCommentRequest("new comment")))
				.isInstanceOf(NotCommentAuthorException.class);
		assertThat(comment.getContent()).isEqualTo("comment");
	}

	@Test
	@DisplayName("댓글 수정 실패 (다른 게시글의 댓글)")
	void updateCommentOfOtherPost() {
		ReflectionTestUtils.setField(post, "id", 2L);
		given(commentRepository.findById(3L)).willReturn(Optional.of(comment));

		assertThatThrownBy(() -> commentService.update(1L, 5L, 3L, new UpdateCommentRequest("new comment")))
				.isInstanceOf(CommentNotFoundException.class);
		assertThat(comment.getContent()).isEqualTo("comment");
	}

	@Test
	@DisplayName("댓글 수정 실패 (댓글 없음)")
	void updateUnknownComment() {
		assertThatThrownBy(() -> commentService.update(1L, 2L, 3L, new UpdateCommentRequest("new comment")))
				.isInstanceOf(CommentNotFoundException.class);
	}

	@Test
	@DisplayName("댓글 삭제 성공")
	void delete() {
		ReflectionTestUtils.setField(post, "id", 2L);
		given(commentRepository.findById(3L)).willReturn(Optional.of(comment));

		commentService.delete(1L, 2L, 3L);

		verify(commentRepository).delete(comment);
	}

	@Test
	@DisplayName("댓글 삭제 실패 (작성자 아님)")
	void deleteByOtherUser() {
		ReflectionTestUtils.setField(post, "id", 2L);
		given(commentRepository.findById(3L)).willReturn(Optional.of(comment));

		assertThatThrownBy(() -> commentService.delete(9L, 2L, 3L))
				.isInstanceOf(NotCommentAuthorException.class);
		verify(commentRepository, never()).delete(any());
	}

	@Test
	@DisplayName("댓글 삭제 실패 (다른 게시글의 댓글)")
	void deleteCommentOfOtherPost() {
		ReflectionTestUtils.setField(post, "id", 2L);
		given(commentRepository.findById(3L)).willReturn(Optional.of(comment));

		assertThatThrownBy(() -> commentService.delete(1L, 5L, 3L))
				.isInstanceOf(CommentNotFoundException.class);
		verify(commentRepository, never()).delete(any());
	}

	@Test
	@DisplayName("댓글 삭제 실패 (댓글 없음)")
	void deleteUnknownComment() {
		assertThatThrownBy(() -> commentService.delete(1L, 2L, 3L))
				.isInstanceOf(CommentNotFoundException.class);
		verify(commentRepository, never()).delete(any());
	}

}
