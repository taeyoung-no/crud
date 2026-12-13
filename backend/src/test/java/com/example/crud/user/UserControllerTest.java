package com.example.crud.user;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.crud.global.security.InvalidRefreshTokenException;
import com.example.crud.global.security.JwtProvider;
import com.example.crud.global.security.TokenCookies;
import com.example.crud.global.security.Tokens;
import jakarta.servlet.http.Cookie;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({TokenCookies.class, JwtProvider.class})
@TestPropertySource(properties = {
		"jwt.secret=dGVzdC1zZWNyZXQta2V5LW11c3QtYmUtMzItYnl0ZXM=",
		"jwt.access-expiration-ms=1800000",
		"jwt.refresh-expiration-ms=86400000"
})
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
				.willReturn(new Tokens("access", "refresh"));

		mockMvc.perform(post("/api/users/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "username", "password": "qwer1234"}
								"""))
				.andExpect(status().isOk())
				.andExpect(cookie().value(TokenCookies.ACCESS_TOKEN, "access"))
				.andExpect(cookie().httpOnly(TokenCookies.ACCESS_TOKEN, true))
				.andExpect(cookie().secure(TokenCookies.ACCESS_TOKEN, true))
				.andExpect(cookie().sameSite(TokenCookies.ACCESS_TOKEN, "Strict"))
				.andExpect(cookie().path(TokenCookies.ACCESS_TOKEN, "/api"))
				.andExpect(cookie().maxAge(TokenCookies.ACCESS_TOKEN, 1800))
				.andExpect(cookie().value(TokenCookies.REFRESH_TOKEN, "refresh"))
				.andExpect(cookie().httpOnly(TokenCookies.REFRESH_TOKEN, true))
				.andExpect(cookie().secure(TokenCookies.REFRESH_TOKEN, true))
				.andExpect(cookie().sameSite(TokenCookies.REFRESH_TOKEN, "Strict"))
				.andExpect(cookie().path(TokenCookies.REFRESH_TOKEN, "/api/users"))
				.andExpect(cookie().maxAge(TokenCookies.REFRESH_TOKEN, 86400));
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
	@DisplayName("토큰 갱신 성공")
	void refresh() throws Exception {
		given(userService.refresh("refresh")).willReturn(new Tokens("newAccess", "newRefresh"));

		mockMvc.perform(post("/api/users/refresh").cookie(new Cookie(TokenCookies.REFRESH_TOKEN, "refresh")))
				.andExpect(status().isOk())
				.andExpect(cookie().value(TokenCookies.ACCESS_TOKEN, "newAccess"))
				.andExpect(cookie().value(TokenCookies.REFRESH_TOKEN, "newRefresh"));
	}

	@Test
	@DisplayName("토큰 갱신 실패 401 (쿠키 누락)")
	void refreshWithoutCookie() throws Exception {
		mockMvc.perform(post("/api/users/refresh"))
				.andExpect(status().isUnauthorized());

		verify(userService, never()).refresh(any());
	}

	@Test
	@DisplayName("토큰 갱신 실패 401 (유효하지 않은 토큰)")
	void refreshWithInvalidToken() throws Exception {
		given(userService.refresh("refresh")).willThrow(new InvalidRefreshTokenException());

		mockMvc.perform(post("/api/users/refresh").cookie(new Cookie(TokenCookies.REFRESH_TOKEN, "refresh")))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("로그아웃 시 세션 및 쿠키 삭제")
	void logout() throws Exception {
		mockMvc.perform(post("/api/users/logout").cookie(new Cookie(TokenCookies.REFRESH_TOKEN, "refresh")))
				.andExpect(status().isOk())
				.andExpect(cookie().maxAge(TokenCookies.ACCESS_TOKEN, 0))
				.andExpect(cookie().maxAge(TokenCookies.REFRESH_TOKEN, 0));

		verify(userService).logout("refresh");
	}

	@Test
	@DisplayName("쿠키 없이 로그아웃")
	void logoutWithoutCookie() throws Exception {
		mockMvc.perform(post("/api/users/logout"))
				.andExpect(status().isOk())
				.andExpect(cookie().maxAge(TokenCookies.ACCESS_TOKEN, 0))
				.andExpect(cookie().maxAge(TokenCookies.REFRESH_TOKEN, 0));

		verify(userService, never()).logout(any());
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
