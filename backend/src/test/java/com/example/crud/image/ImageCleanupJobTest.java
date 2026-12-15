package com.example.crud.image;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Limit;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@ExtendWith(MockitoExtension.class)
class ImageCleanupJobTest {

	private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 12, 4, 0);
	private static final Clock CLOCK = Clock.fixed(NOW.atZone(ZoneId.systemDefault()).toInstant(),
			ZoneId.systemDefault());
	private static final Limit BATCH = Limit.of(1000);

	@Mock
	private ImageRepository imageRepository;

	@Mock
	private ImageStorage imageStorage;

	@Mock
	private PlatformTransactionManager transactionManager;

	private ImageCleanupJob imageCleanupJob;

	@BeforeEach
	void setUp() {
		imageCleanupJob = new ImageCleanupJob(imageRepository, imageStorage, CLOCK,
				new TransactionTemplate(transactionManager));
	}

	@Test
	@DisplayName("24시간 지난 PENDING을 DELETED로 바꿈")
	void expirePending() {
		imageCleanupJob.cleanUp();

		verify(imageRepository).expirePending(NOW.minusHours(24), NOW);
	}

	@Test
	@DisplayName("S3에서 지운 사진만 DB에서 지움")
	void deleteImages() {
		given(imageRepository.findDeletedImageKeys(BATCH)).willReturn(List.of("key1", "key2"));
		given(imageStorage.deleteAll(List.of("key1", "key2"))).willReturn(List.of("key1", "key2"));

		imageCleanupJob.cleanUp();

		verify(imageRepository).deleteDeletedByImageKeys(List.of("key1", "key2"));
		verify(imageRepository, times(1)).findDeletedImageKeys(BATCH);
	}

	@Test
	@DisplayName("1000개를 꽉 채워 가져오면 남은 게 있는지 한 번 더 확인")
	void deleteImagesInBatches() {
		List<String> firstBatch = keys(1000);
		given(imageRepository.findDeletedImageKeys(BATCH)).willReturn(firstBatch, List.of("last"));
		given(imageStorage.deleteAll(firstBatch)).willReturn(firstBatch);
		given(imageStorage.deleteAll(List.of("last"))).willReturn(List.of("last"));

		imageCleanupJob.cleanUp();

		verify(imageRepository).deleteDeletedByImageKeys(firstBatch);
		verify(imageRepository).deleteDeletedByImageKeys(List.of("last"));
		verify(imageRepository, times(2)).findDeletedImageKeys(BATCH);
	}

	@Test
	@DisplayName("S3에서 일부를 못 지우면 지운 것만 DB에서 지우고 멈춤")
	void stopWhenSomeNotDeleted() {
		List<String> batch = keys(1000);
		List<String> deleted = batch.subList(0, 999);
		given(imageRepository.findDeletedImageKeys(BATCH)).willReturn(batch);
		given(imageStorage.deleteAll(batch)).willReturn(deleted);

		imageCleanupJob.cleanUp();

		verify(imageRepository).deleteDeletedByImageKeys(deleted);
		verify(imageRepository, times(1)).findDeletedImageKeys(BATCH);
	}

	@Test
	@DisplayName("S3에서 하나도 못 지우면 DB도 그대로 두고 멈춤")
	void stopWhenNothingDeleted() {
		given(imageRepository.findDeletedImageKeys(BATCH)).willReturn(List.of("key1"));
		given(imageStorage.deleteAll(List.of("key1"))).willReturn(List.of());

		imageCleanupJob.cleanUp();

		verify(imageRepository, never()).deleteDeletedByImageKeys(any());
	}

	@Test
	@DisplayName("지울 사진이 없으면 S3를 부르지 않음")
	void nothingToDelete() {
		imageCleanupJob.cleanUp();

		verify(imageStorage, never()).deleteAll(any());
		verify(imageRepository, never()).deleteDeletedByImageKeys(any());
	}

	private static List<String> keys(int count) {
		return IntStream.range(0, count).mapToObj(i -> "key" + i).toList();
	}

}
