package com.example.crud.image;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.crud.post.Post;
import com.example.crud.post.PostRepository;
import com.example.crud.user.User;
import com.example.crud.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Limit;

@DataJpaTest
class ImageRepositoryTest {

	private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 12, 12, 0);

	@Autowired
	private ImageRepository imageRepository;

	@Autowired
	private PostRepository postRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private EntityManager entityManager;

	private User me;
	private User other;
	private Post post;

	@BeforeEach
	void setUp() {
		me = userRepository.save(new User("username", "qwer1234"));
		other = userRepository.save(new User("otheruser", "qwer1234"));
		post = postRepository.save(new Post("title", "content", me));
	}

	@Test
	@DisplayName("PENDING -> ATTACHED와 권한 검사")
	void attach() {
		saveImage("mine", me);
		saveImage("others", other);
		saveImage("attached", me);
		imageRepository.attach(post, List.of("attached"), me.getId(), NOW);

		int attached = imageRepository.attach(post, List.of("mine", "others", "attached", "missing"), me.getId(), NOW);

		assertThat(attached).isEqualTo(1);
		assertThat(statusOf("mine")).isEqualTo(ImageStatus.ATTACHED);
		assertThat(postIdOf("mine")).isEqualTo(post.getId());
		assertThat(statusOf("others")).isEqualTo(ImageStatus.PENDING);
		assertThat(postIdOf("others")).isNull();
	}

	@Test
	@DisplayName("DELETED -> ATTACHED 불가능")
	void attachDeleted() {
		saveImage("key1", me);
		imageRepository.attach(post, List.of("key1"), me.getId(), NOW);
		imageRepository.detachAllByPostId(post.getId(), NOW);

		int attached = imageRepository.attach(post, List.of("key1"), me.getId(), NOW);

		assertThat(attached).isZero();
		assertThat(statusOf("key1")).isEqualTo(ImageStatus.DELETED);
	}

	@Test
	@DisplayName("사진 정렬")
	void findImageKeysByPostId() {
		saveImage("key1", me);
		saveImage("key2", me);
		saveImage("key3", me);
		imageRepository.attach(post, List.of("key3", "key1", "key2"), me.getId(), NOW);

		assertThat(imageRepository.findImageKeysByPostId(post.getId())).containsExactly("key1", "key2", "key3");
	}

	@Test
	@DisplayName("사진 전부 삭제")
	void detachAllByPostId() {
		saveImage("key1", me);
		saveImage("key2", me);
		imageRepository.attach(post, List.of("key1", "key2"), me.getId(), NOW);

		imageRepository.detachAllByPostId(post.getId(), NOW);

		assertThat(statusOf("key1")).isEqualTo(ImageStatus.DELETED);
		assertThat(statusOf("key2")).isEqualTo(ImageStatus.DELETED);
		assertThat(postIdOf("key1")).isNull();
		assertThat(imageRepository.findImageKeysByPostId(post.getId())).isEmpty();
	}

	@Test
	@DisplayName("사진 일부 삭제")
	void detachByPostIdExcept() {
		saveImage("key1", me);
		saveImage("key2", me);
		saveImage("key3", me);
		imageRepository.attach(post, List.of("key1", "key2", "key3"), me.getId(), NOW);

		imageRepository.detachByPostIdExcept(post.getId(), List.of("key2", "new"), NOW);

		assertThat(imageRepository.findImageKeysByPostId(post.getId())).containsExactly("key2");
		assertThat(statusOf("key1")).isEqualTo(ImageStatus.DELETED);
		assertThat(statusOf("key3")).isEqualTo(ImageStatus.DELETED);
	}

	@Test
	@DisplayName("PENDING -> DELETED (오래된 것만)")
	void expirePending() {
		saveImage("old", me, NOW.minusHours(25));
		saveImage("exactly", me, NOW.minusHours(24));
		saveImage("recent", me, NOW.minusHours(1));
		saveImage("attachedOld", me, NOW.minusHours(25));
		imageRepository.attach(post, List.of("attachedOld"), me.getId(), NOW.minusHours(25));

		int expired = imageRepository.expirePending(NOW.minusHours(24), NOW);

		assertThat(expired).isEqualTo(1);
		assertThat(statusOf("old")).isEqualTo(ImageStatus.DELETED);
		assertThat(statusOf("exactly")).isEqualTo(ImageStatus.PENDING);
		assertThat(statusOf("recent")).isEqualTo(ImageStatus.PENDING);
		assertThat(statusOf("attachedOld")).isEqualTo(ImageStatus.ATTACHED);
	}

	@Test
	@DisplayName("DELETED 조회")
	void findDeletedImageKeys() {
		saveImage("pending", me);
		for (String key : List.of("key1", "key2", "key3")) {
			saveImage(key, me);
		}
		imageRepository.attach(post, List.of("key1", "key2", "key3"), me.getId(), NOW);
		imageRepository.detachAllByPostId(post.getId(), NOW);

		assertThat(imageRepository.findDeletedImageKeys(Limit.of(2))).containsExactly("key1", "key2");
		assertThat(imageRepository.findDeletedImageKeys(Limit.of(10))).containsExactly("key1", "key2", "key3");
	}

	@Test
	@DisplayName("DELETED 삭제")
	void deleteDeletedByImageKeys() {
		saveImage("deleted", me);
		saveImage("attached", me);
		saveImage("pending", me);
		imageRepository.attach(post, List.of("deleted"), me.getId(), NOW);
		imageRepository.detachAllByPostId(post.getId(), NOW);
		imageRepository.attach(post, List.of("attached"), me.getId(), NOW);

		imageRepository.deleteDeletedByImageKeys(List.of("deleted", "attached", "pending"));

		assertThat(statusOf("deleted")).isNull();
		assertThat(statusOf("attached")).isEqualTo(ImageStatus.ATTACHED);
		assertThat(statusOf("pending")).isEqualTo(ImageStatus.PENDING);
	}

	private void saveImage(String key, User owner) {
		saveImage(key, owner, NOW);
	}

	private void saveImage(String key, User owner, LocalDateTime createdAt) {
		imageRepository.save(new Image(key, owner.getId(), createdAt));
		entityManager.flush();
	}

	private ImageStatus statusOf(String key) {
		return entityManager.createQuery("select i.status from Image i where i.imageKey = :key", ImageStatus.class)
				.setParameter("key", key)
				.getResultStream()
				.findFirst()
				.orElse(null);
	}

	private Long postIdOf(String key) {
		return entityManager.createQuery("select p.id from Image i left join i.post p where i.imageKey = :key", Long.class)
				.setParameter("key", key)
				.getSingleResult();
	}

}
