package com.example.crud.post;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.crud.global.page.CursorResponse;
import com.example.crud.image.ImageResponse;
import com.example.crud.image.InvalidImageException;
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

@WebMvcTest(PostController.class)
@AutoConfigureMockMvc(addFilters = false)
class PostControllerTest {

	private static final PostResponse RESPONSE = new PostResponse(1L, "title", "content",
			new UserResponse(1L, "username"), LocalDateTime.of(2026, 12, 11, 12, 0),
			List.of(new ImageResponse("key1", "url1"), new ImageResponse("key2", "url2")), 3L);

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private PostService postService;

	@AfterEach
	void clearAuthentication() {
		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("게시글 작성 성공")
	void create() throws Exception {
		loginAs(1L);
		given(postService.create(1L, new CreatePostRequest("title", "content", List.of("key1", "key2"))))
				.willReturn(RESPONSE);

		mockMvc.perform(post("/api/posts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title": "title", "content": "content", "imageKeys": ["key1", "key2"]}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.title").value("title"))
				.andExpect(jsonPath("$.content").value("content"))
				.andExpect(jsonPath("$.author.id").value(1))
				.andExpect(jsonPath("$.author.username").value("username"))
				.andExpect(jsonPath("$.createdAt").value("2026-12-11T12:00:00"))
				.andExpect(jsonPath("$.images[0].key").value("key1"))
				.andExpect(jsonPath("$.images[0].url").value("url1"))
				.andExpect(jsonPath("$.images[1].key").value("key2"))
				.andExpect(jsonPath("$.images[1].url").value("url2"))
				.andExpect(jsonPath("$.likeCount").value(3));
	}

	@Test
	@DisplayName("사진 없이 게시글 작성")
	void createWithoutImages() throws Exception {
		loginAs(1L);
		given(postService.create(1L, new CreatePostRequest("title", "content", null))).willReturn(RESPONSE);

		mockMvc.perform(post("/api/posts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title": "title", "content": "content"}
								"""))
				.andExpect(status().isOk());
	}

	@Test
	@DisplayName("게시글 작성 시 사진 오류 400")
	void createWithInvalidImage() throws Exception {
		loginAs(1L);
		given(postService.create(1L, new CreatePostRequest("title", "content", List.of("other"))))
				.willThrow(new InvalidImageException());

		mockMvc.perform(post("/api/posts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title": "title", "content": "content", "imageKeys": ["other"]}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("게시글 형식 오류 400")
	void createWithInvalidRequest() throws Exception {
		loginAs(1L);

		mockMvc.perform(post("/api/posts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title": "   ", "content": "content"}
								"""))
				.andExpect(status().isBadRequest());

		verify(postService, never()).create(anyLong(), any());
	}

	@Test
	@DisplayName("게시글 조회 성공")
	void getPost() throws Exception {
		given(postService.getPost(1L)).willReturn(RESPONSE);

		mockMvc.perform(get("/api/posts/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.title").value("title"));
	}

	@Test
	@DisplayName("게시글 조회 실패 404")
	void getPostNotFound() throws Exception {
		given(postService.getPost(1L)).willThrow(new PostNotFoundException());

		mockMvc.perform(get("/api/posts/1"))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("게시글 목록 조회 (첫 페이지)")
	void getPosts() throws Exception {
		given(postService.getPosts(null, 20)).willReturn(new CursorResponse<>(List.of(RESPONSE), 1L, true));

		mockMvc.perform(get("/api/posts"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].id").value(1))
				.andExpect(jsonPath("$.content[0].title").value("title"))
				.andExpect(jsonPath("$.nextCursor").value(1))
				.andExpect(jsonPath("$.hasNext").value(true));
	}

	@Test
	@DisplayName("게시글 목록 조회 (마지막 페이지)")
	void getPostsWithCursor() throws Exception {
		given(postService.getPosts(10L, 5)).willReturn(new CursorResponse<>(List.of(), null, false));

		mockMvc.perform(get("/api/posts").param("cursor", "10").param("size", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nextCursor").isEmpty())
				.andExpect(jsonPath("$.hasNext").value(false));

		verify(postService).getPosts(10L, 5);
	}

	@Test
	@DisplayName("게시글 목록 파라미터 형식 오류 400")
	void getPostsWithInvalidParam() throws Exception {
		mockMvc.perform(get("/api/posts").param("cursor", "abc"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(get("/api/posts").param("size", "0"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(get("/api/posts").param("size", "101"))
				.andExpect(status().isBadRequest());

		verify(postService, never()).getPosts(any(), anyInt());
	}

	@Test
	@DisplayName("인기순 조회")
	void getPopularPosts() throws Exception {
		given(postService.getPopularPosts()).willReturn(List.of(RESPONSE));

		mockMvc.perform(get("/api/posts/popular"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].likeCount").value(3));
	}

	@Test
	@DisplayName("좋아요 성공")
	void like() throws Exception {
		loginAs(1L);

		mockMvc.perform(post("/api/posts/2/likes"))
				.andExpect(status().isOk());

		verify(postService).like(1L, 2L);
	}

	@Test
	@DisplayName("좋아요 중복 409")
	void likeTwice() throws Exception {
		loginAs(1L);
		willThrow(new AlreadyLikedException()).given(postService).like(1L, 2L);

		mockMvc.perform(post("/api/posts/2/likes"))
				.andExpect(status().isConflict());
	}

	@Test
	@DisplayName("좋아요 실패 404 (게시글 없음)")
	void likeUnknownPost() throws Exception {
		loginAs(1L);
		willThrow(new PostNotFoundException()).given(postService).like(1L, 2L);

		mockMvc.perform(post("/api/posts/2/likes"))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("게시글 수정 성공")
	void update() throws Exception {
		loginAs(1L);
		given(postService.update(1L, 2L, new UpdatePostRequest("title", "content", null))).willReturn(RESPONSE);

		mockMvc.perform(put("/api/posts/2")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title": "title", "content": "content"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.title").value("title"))
				.andExpect(jsonPath("$.content").value("content"));
	}

	@Test
	@DisplayName("게시글 수정 시 사진 목록 전달")
	void updateWithImages() throws Exception {
		loginAs(1L);
		given(postService.update(1L, 2L, new UpdatePostRequest("title", "content", List.of("key2", "key3"))))
				.willReturn(RESPONSE);

		mockMvc.perform(put("/api/posts/2")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title": "title", "content": "content", "imageKeys": ["key2", "key3"]}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.images[0].key").value("key1"));
	}

	@Test
	@DisplayName("게시글 수정 시 사진 오류 400")
	void updateWithInvalidImage() throws Exception {
		loginAs(1L);
		given(postService.update(1L, 2L, new UpdatePostRequest("title", "content", List.of("other"))))
				.willThrow(new InvalidImageException());

		mockMvc.perform(put("/api/posts/2")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title": "title", "content": "content", "imageKeys": ["other"]}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("게시글 수정 형식 오류 400")
	void updateWithInvalidRequest() throws Exception {
		loginAs(1L);

		mockMvc.perform(put("/api/posts/2")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title": "   ", "content": "content"}
								"""))
				.andExpect(status().isBadRequest());

		verify(postService, never()).update(anyLong(), anyLong(), any());
	}

	@Test
	@DisplayName("게시글 수정 실패 403 (작성자 아님)")
	void updateByOtherUser() throws Exception {
		loginAs(1L);
		given(postService.update(1L, 2L, new UpdatePostRequest("title", "content", null)))
				.willThrow(new NotPostAuthorException());

		mockMvc.perform(put("/api/posts/2")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title": "title", "content": "content"}
								"""))
				.andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("게시글 수정 실패 404 (게시글 없음)")
	void updateUnknownPost() throws Exception {
		loginAs(1L);
		given(postService.update(1L, 2L, new UpdatePostRequest("title", "content", null)))
				.willThrow(new PostNotFoundException());

		mockMvc.perform(put("/api/posts/2")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title": "title", "content": "content"}
								"""))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("게시글 삭제 성공")
	void deletePost() throws Exception {
		loginAs(1L);

		mockMvc.perform(delete("/api/posts/2"))
				.andExpect(status().isOk());

		verify(postService).delete(1L, 2L);
	}

	@Test
	@DisplayName("게시글 삭제 실패 403 (작성자 아님)")
	void deleteByOtherUser() throws Exception {
		loginAs(1L);
		willThrow(new NotPostAuthorException()).given(postService).delete(1L, 2L);

		mockMvc.perform(delete("/api/posts/2"))
				.andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("게시글 삭제 실패 404 (게시글 없음)")
	void deleteUnknownPost() throws Exception {
		loginAs(1L);
		willThrow(new PostNotFoundException()).given(postService).delete(1L, 2L);

		mockMvc.perform(delete("/api/posts/2"))
				.andExpect(status().isNotFound());
	}

	private void loginAs(Long userId) {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(userId, null, List.of()));
	}

}
