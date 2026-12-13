package com.example.crud.comment;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.crud.post.PostNotFoundException;
import com.example.crud.user.UserResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CommentController.class)
@AutoConfigureMockMvc(addFilters = false)
class CommentControllerTest {

	private static final CommentResponse RESPONSE = new CommentResponse(1L, "comment",
			new UserResponse(1L, "username"), LocalDateTime.of(2026, 12, 11, 12, 0));

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CommentService commentService;

	@AfterEach
	void clearAuthentication() {
		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("댓글 작성 성공")
	void create() throws Exception {
		loginAs(1L);
		given(commentService.create(1L, 2L, new CreateCommentRequest("comment"))).willReturn(RESPONSE);

		mockMvc.perform(post("/api/posts/2/comments")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"content": "comment"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.content").value("comment"))
				.andExpect(jsonPath("$.author.id").value(1))
				.andExpect(jsonPath("$.author.username").value("username"))
				.andExpect(jsonPath("$.createdAt").value("2026-12-11T12:00:00"));
	}

	@Test
	@DisplayName("댓글 형식 오류 400")
	void createWithInvalidRequest() throws Exception {
		loginAs(1L);

		mockMvc.perform(post("/api/posts/2/comments")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"content": "   "}
								"""))
				.andExpect(status().isBadRequest());

		verify(commentService, never()).create(anyLong(), anyLong(), any());
	}

	@Test
	@DisplayName("댓글 작성 실패 404 (게시글 없음)")
	void createOnUnknownPost() throws Exception {
		loginAs(1L);
		given(commentService.create(1L, 2L, new CreateCommentRequest("comment")))
				.willThrow(new PostNotFoundException());

		mockMvc.perform(post("/api/posts/2/comments")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"content": "comment"}
								"""))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("댓글 조회")
	void getComments() throws Exception {
		given(commentService.getComments(2L)).willReturn(List.of(RESPONSE));

		mockMvc.perform(get("/api/posts/2/comments"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].content").value("comment"));
	}

	@Test
	@DisplayName("댓글 조회 실패 404 (게시글 없음)")
	void getCommentsOfUnknownPost() throws Exception {
		given(commentService.getComments(2L)).willThrow(new PostNotFoundException());

		mockMvc.perform(get("/api/posts/2/comments"))
				.andExpect(status().isNotFound());
	}

	private void loginAs(Long userId) {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(userId, null, List.of()));
	}

}
