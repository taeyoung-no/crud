package com.example.crud.post;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.crud.user.User;
import com.example.crud.user.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class PostLikeConcurrencyTest {

	private static final int USER_COUNT = 100;
	private static final String USERNAME_PREFIX = "concurrency-test-";

	@Autowired
	private PostService postService;

	@Autowired
	private PostRepository postRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	private Long postId;
	private final List<Long> userIds = new ArrayList<>();

	@BeforeEach
	void setUp() {
		User author = userRepository.save(new User(USERNAME_PREFIX + "author", "qwer1234"));
		postId = postRepository.save(new Post("title", "content", author, List.of())).getId();
		for (int i = 0; i < USER_COUNT; i++) {
			userIds.add(userRepository.save(new User(USERNAME_PREFIX + i, "qwer1234")).getId());
		}
	}

	@AfterEach
	void tearDown() {
		jdbcTemplate.update("delete from post_like where post_id = ?", postId);
		jdbcTemplate.update("delete from post where id = ?", postId);
		jdbcTemplate.update("delete from users where username like ?", USERNAME_PREFIX + "%");
	}

	@Test
	@DisplayName("좋아요 동시성")
	void likeConcurrently() throws InterruptedException {
		ExecutorService executor = Executors.newFixedThreadPool(USER_COUNT);
		CountDownLatch ready = new CountDownLatch(1);
		CountDownLatch done = new CountDownLatch(USER_COUNT);

		for (Long userId : userIds) {
			executor.submit(() -> {
				try {
					ready.await();
					postService.like(userId, postId);
				} catch (Exception ignored) {
				} finally {
					done.countDown();
				}
			});
		}
		ready.countDown();
		done.await();
		executor.shutdown();

		long likeCount = postRepository.findById(postId).orElseThrow().getLikeCount();
		Long likeRows = jdbcTemplate.queryForObject("select count(*) from post_like where post_id = ?", Long.class,
				postId);
		assertThat(likeRows).isEqualTo(USER_COUNT);
		assertThat(likeCount).isEqualTo(USER_COUNT);
	}

}
