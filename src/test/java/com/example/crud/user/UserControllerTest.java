package com.example.crud.user;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserService userService;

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

}
