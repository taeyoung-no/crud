package com.example.crud.image;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImageServiceTest {

	private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 12, 12, 0);
	private static final Clock CLOCK = Clock.fixed(NOW.atZone(ZoneId.systemDefault()).toInstant(),
			ZoneId.systemDefault());

	@Mock
	private ImageRepository imageRepository;

	@Mock
	private ImageStorage imageStorage;

	private ImageService imageService;

	@BeforeEach
	void setUp() {
		imageService = new ImageService(imageRepository, imageStorage, CLOCK);
	}

	@Test
	@DisplayName("이미지 저장")
	void createUploadUrl() {
		given(imageStorage.createUploadUrl(startsWith("posts/1/"), eq("image/jpeg"))).willReturn("upload-url");

		UploadUrlResponse response = imageService.createUploadUrl(1L, "image/jpeg");

		assertThat(response.key()).startsWith("posts/1/");
		assertThat(response.uploadUrl()).isEqualTo("upload-url");
		verify(imageRepository).save(argThat(image -> image.getImageKey().equals(response.key())));
	}

	@Test
	@DisplayName("발급할 때마다 다른 key")
	void createUploadUrlTwice() {
		given(imageStorage.createUploadUrl(any(), any())).willReturn("upload-url");

		String first = imageService.createUploadUrl(1L, "image/jpeg").key();
		String second = imageService.createUploadUrl(1L, "image/jpeg").key();

		assertThat(first).isNotEqualTo(second);
	}

}
