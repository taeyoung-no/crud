package com.example.crud.global.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.crud.user.UserResponse;
import com.example.crud.user.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import jakarta.servlet.http.Cookie;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest
@Import({SecurityConfig.class, JwtProvider.class, TokenCookies.class})
@TestPropertySource(properties = {
		"jwt.secret=dGVzdC1zZWNyZXQta2V5LW11c3QtYmUtMzItYnl0ZXM=",
		"jwt.access-expiration-ms=3600000",
		"jwt.refresh-expiration-ms=3600000"
})
class SecurityConfigTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JwtProvider jwtProvider;

	@MockitoBean
	private UserService userService;

	@Test
	@DisplayName("회원가입은 토큰 불필요")
	void signupIsPublic() throws Exception {
		given(userService.signup(any())).willReturn(new UserResponse(1L, "username"));

		mockMvc.perform(post("/api/users/signup")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "username", "password": "qwer1234"}
								"""))
				.andExpect(status().isOk());
	}

	@Test
	@DisplayName("로그인은 토큰 불필요")
	void loginIsPublic() throws Exception {
		given(userService.login(any())).willReturn(new Tokens("access", "refresh"));

		mockMvc.perform(post("/api/users/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "username", "password": "qwer1234"}
								"""))
				.andExpect(status().isOk());
	}

	@Test
	@DisplayName("토큰 갱신은 액세스 토큰 불필요")
	void refreshIsPublic() throws Exception {
		given(userService.refresh("refresh")).willReturn(new Tokens("access", "refresh"));

		mockMvc.perform(post("/api/users/refresh").cookie(new Cookie(TokenCookies.REFRESH_TOKEN, "refresh")))
				.andExpect(status().isOk());
	}

	@Test
	@DisplayName("로그아웃은 액세스 토큰 불필요")
	void logoutIsPublic() throws Exception {
		mockMvc.perform(post("/api/users/logout").cookie(new Cookie(TokenCookies.REFRESH_TOKEN, "refresh")))
				.andExpect(status().isOk());
	}

	@Test
	@DisplayName("내 정보 조회는 토큰 필요")
	void meRequiresToken() throws Exception {
		mockMvc.perform(get("/api/users/me"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("공개로 지정하지 않은 경로는 토큰 필요")
	void otherPathsRequireToken() throws Exception {
		mockMvc.perform(get("/api/anything"))
				.andExpect(status().isUnauthorized());
	}

}
