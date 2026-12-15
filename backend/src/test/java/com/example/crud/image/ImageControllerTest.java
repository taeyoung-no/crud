package com.example.crud.image;

import static org.mockito.ArgumentMatchers.any;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
	private ImageService imageService;

	@AfterEach
	void clearAuthentication() {
		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("업로드 주소 발급")
	void createUploadUrl() throws Exception {
		loginAs(1L);
		given(imageService.createUploadUrl(1L, "image/jpeg"))
				.willReturn(new UploadUrlResponse("posts/1/abc", "upload-url"));

		mockMvc.perform(post("/api/images/upload-url")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"contentType": "image/jpeg"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.key").value("posts/1/abc"))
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

		verify(imageService, never()).createUploadUrl(any(), any());
	}

	@ParameterizedTest
	@ValueSource(strings = {"image/gif", "image/svg+xml", "application/pdf", "image/jpeg2", "ximage/jpeg"})
	@DisplayName("jpeg, png, webp가 아닌 형식 400")
	void createUploadUrlWithUnsupportedType(String contentType) throws Exception {
		loginAs(1L);

		mockMvc.perform(post("/api/images/upload-url")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"contentType\": \"" + contentType + "\"}"))
				.andExpect(status().isBadRequest());

		verify(imageService, never()).createUploadUrl(any(), any());
	}

	@ParameterizedTest
	@ValueSource(strings = {"image/jpeg", "image/png", "image/webp"})
	@DisplayName("jpeg, png, webp는 발급")
	void createUploadUrlWithSupportedType(String contentType) throws Exception {
		loginAs(1L);
		given(imageService.createUploadUrl(1L, contentType))
				.willReturn(new UploadUrlResponse("posts/1/abc", "upload-url"));

		mockMvc.perform(post("/api/images/upload-url")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"contentType\": \"" + contentType + "\"}"))
				.andExpect(status().isOk());
	}

	private void loginAs(Long userId) {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(userId, null, List.of()));
	}

}
