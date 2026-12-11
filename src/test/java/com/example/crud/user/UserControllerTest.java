package com.example.crud.user;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserService userService;

	@AfterEach
	void clearAuthentication() {
		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("회원가입 성공")
	void signup() throws Exception {
		given(userService.signup(new SignupRequest("username", "qwer1234")))
				.willReturn(new UserResponse(1L, "username"));

		mockMvc.perform(post("/api/users/signup")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "username", "password": "qwer1234"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.username").value("username"));
	}

	@Test
	@DisplayName("형식 오류 400")
	void signupWithInvalidRequest() throws Exception {
		mockMvc.perform(post("/api/users/signup")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "user", "password": "qwe123"}
								"""))
				.andExpect(status().isBadRequest());

		verify(userService, never()).signup(any());
	}

	@Test
	@DisplayName("username 중복 409")
	void signupWithDuplicateUsername() throws Exception {
		given(userService.signup(any())).willThrow(new DuplicateUsernameException());

		mockMvc.perform(post("/api/users/signup")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "username", "password": "qwer1234"}
								"""))
				.andExpect(status().isConflict());
	}

	@Test
	@DisplayName("로그인 성공")
	void login() throws Exception {
		given(userService.login(new LoginRequest("username", "qwer1234")))
				.willReturn(new LoginResponse("token"));

		mockMvc.perform(post("/api/users/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "username", "password": "qwer1234"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").value("token"));
	}

	@Test
	@DisplayName("로그인 형식 오류 400")
	void loginWithInvalidRequest() throws Exception {
		mockMvc.perform(post("/api/users/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "    ", "password": "qwer1234"}
								"""))
				.andExpect(status().isBadRequest());

		verify(userService, never()).login(any());
	}

	@Test
	@DisplayName("로그인 실패 401")
	void loginFailed() throws Exception {
		given(userService.login(any())).willThrow(new InvalidLoginException());

		mockMvc.perform(post("/api/users/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "username", "password": "qwer1234"}
								"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("내 정보 조회 성공")
	void me() throws Exception {
		loginAs(1L);
		given(userService.getUser(1L)).willReturn(new UserResponse(1L, "username"));

		mockMvc.perform(get("/api/users/me"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.username").value("username"));
	}

	@Test
	@DisplayName("내 정보 조회 실패 404")
	void meNotFound() throws Exception {
		loginAs(1L);
		given(userService.getUser(1L)).willThrow(new UserNotFoundException());

		mockMvc.perform(get("/api/users/me"))
				.andExpect(status().isNotFound());
	}

	private void loginAs(Long userId) {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(userId, null, List.of()));
	}

}
