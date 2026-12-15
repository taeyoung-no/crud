package com.example.crud.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.crud.image.Image;
import com.example.crud.image.ImageRepository;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.test.util.ReflectionTestUtils;

@DataJpaTest
class PostRepositoryTest {

	@Autowired
	private PostRepository postRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ImageRepository imageRepository;

	@Autowired
	private EntityManager entityManager;

	private User author;

	@BeforeEach
	void saveAuthor() {
		author = userRepository.save(new User("username", "qwer1234"));
	}

	@Test
	@DisplayName("사진 정렬")
	void findImages() {
		Post saved = postRepository.save(new Post("title", "content", author));
		for (String key : List.of("key1", "key2", "key3")) {
			imageRepository.save(new Image(key, author.getId(), LocalDateTime.now()));
		}
		imageRepository.attach(saved, List.of("key3", "key1", "key2"), author.getId(), LocalDateTime.now());
		entityManager.flush();
		entityManager.clear();

		Post found = postRepository.findById(saved.getId()).orElseThrow();

		assertThat(found.getImages()).extracting(Image::getImageKey).containsExactly("key1", "key2", "key3");
	}

	@Test
	@DisplayName("작성자 없는 게시글")
	void saveWithoutAuthor() {
		assertThatThrownBy(() -> postRepository.save(new Post("title", "content", null)))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	@DisplayName("커서 페이지네이션과 최신순 정렬")
	void findByIdLessThanOrderByIdDesc() {
		postRepository.save(new Post("title1", "content1", author));
		postRepository.save(new Post("title2", "content2", author));
		Post third = postRepository.save(new Post("title3", "content3", author));

		List<Post> firstPage = postRepository.findByIdLessThanOrderByIdDesc(Long.MAX_VALUE, Limit.of(2));
		List<Post> nextPage = postRepository.findByIdLessThanOrderByIdDesc(third.getId(), Limit.of(2));

		assertThat(firstPage).extracting(Post::getTitle).containsExactly("title3", "title2");
		assertThat(nextPage).extracting(Post::getTitle).containsExactly("title2", "title1");
	}

	@Test
	@DisplayName("인기순 정렬")
	void findTop20ByCreatedAtGreaterThanEqualOrderByLikeCountDescIdDesc() {
		LocalDateTime since = LocalDateTime.now().minusDays(7);
		Post oldPopular = new Post("oldPopular", "content", author);
		ReflectionTestUtils.setField(oldPopular, "likeCount", 100L);
		ReflectionTestUtils.setField(oldPopular, "createdAt", since.minusDays(1));
		postRepository.save(oldPopular);
		Post twoLikes = new Post("twoLikes", "content", author);
		ReflectionTestUtils.setField(twoLikes, "likeCount", 2L);
		postRepository.save(twoLikes);
		Post oneLike = new Post("oneLike", "content", author);
		ReflectionTestUtils.setField(oneLike, "likeCount", 1L);
		postRepository.save(oneLike);
		for (int i = 1; i <= 20; i++) {
			postRepository.save(new Post("title" + i, "content" + i, author));
		}

		List<Post> popular = postRepository.findTop20ByCreatedAtGreaterThanEqualOrderByLikeCountDescIdDesc(since);

		assertThat(popular).hasSize(20);
		assertThat(popular).extracting(Post::getTitle).startsWith("twoLikes", "oneLike", "title20", "title19");
		assertThat(popular).extracting(Post::getTitle).doesNotContain("oldPopular", "title1", "title2");
	}

	@Test
	@DisplayName("좋아요 수 1씩 증가")
	void incrementLikeCount() {
		Post post = postRepository.save(new Post("title", "content", author));

		postRepository.incrementLikeCount(post.getId());
		postRepository.incrementLikeCount(post.getId());
		entityManager.clear();

		assertThat(postRepository.findById(post.getId()).orElseThrow().getLikeCount()).isEqualTo(2);
	}

}
