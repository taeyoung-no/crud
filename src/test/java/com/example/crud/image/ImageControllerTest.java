package com.example.crud.image;

import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ImageController.class)
@AutoConfigureMockMvc(addFilters = false)
class ImageControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ImageStorage imageStorage;

	@AfterEach
	void clearAuthentication() {
		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("업로드 주소 발급")
	void createUploadUrl() throws Exception {
		loginAs(1L);
		given(imageStorage.createUploadUrl(ArgumentMatchers.startsWith("posts/1/"), eq("image/jpeg")))
				.willReturn("upload-url");

		mockMvc.perform(post("/api/images/upload-url")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"contentType": "image/jpeg"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.key").value(startsWith("posts/1/")))
				.andExpect(jsonPath("$.uploadUrl").value("upload-url"));
	}

	@Test
	@DisplayName("업로드 주소 형식 오류 400")
	void createUploadUrlWithInvalidRequest() throws Exception {
		loginAs(1L);

		mockMvc.perform(post("/api/images/upload-url")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"contentType": ""}
								"""))
				.andExpect(status().isBadRequest());

		verify(imageStorage, never()).createUploadUrl(anyString(), any());
	}

	private void loginAs(Long userId) {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(userId, null, List.of()));
	}

}
