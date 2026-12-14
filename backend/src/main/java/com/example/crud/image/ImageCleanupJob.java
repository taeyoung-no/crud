package com.example.crud.image;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Limit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class ImageCleanupJob {

	private static final Duration PENDING_TTL = Duration.ofHours(24);
	private static final int BATCH_SIZE = 1000;

	private final ImageRepository imageRepository;
	private final ImageStorage imageStorage;
	private final Clock clock;
	private final TransactionTemplate transactionTemplate;

	public ImageCleanupJob(ImageRepository imageRepository, ImageStorage imageStorage, Clock clock,
			TransactionTemplate transactionTemplate) {
		this.imageRepository = imageRepository;
		this.imageStorage = imageStorage;
		this.clock = clock;
		this.transactionTemplate = transactionTemplate;
	}

	@Scheduled(cron = "${image.cleanup.cron}")
	public void cleanUp() {
		LocalDateTime now = LocalDateTime.now(clock);
		Integer expired = transactionTemplate.execute(status ->
				imageRepository.expirePending(now.minus(PENDING_TTL), now));

		int total = 0;
		while (true) {
			List<String> keys = imageRepository.findDeletedImageKeys(Limit.of(BATCH_SIZE));
			if (keys.isEmpty()) {
				break;
			}
			List<String> deleted = imageStorage.deleteAll(keys);
			if (!deleted.isEmpty()) {
				transactionTemplate.executeWithoutResult(status -> imageRepository.deleteDeletedByImageKeys(deleted));
			}
			total += deleted.size();
			if (deleted.size() < keys.size()) {
				break;
			}
			if (keys.size() < BATCH_SIZE) {
				break;
			}
		}
	}

}
