package com.example.crud.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.crud.user.User;
import com.example.crud.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@DataJpaTest
class PostRepositoryTest {

	@Autowired
	private PostRepository postRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private EntityManager entityManager;

	private User author;

	@BeforeEach
	void saveAuthor() {
		author = userRepository.save(new User("username", "qwer1234"));
	}

	@Test
	@DisplayName("게시글 저장 시 사진도 순서대로 저장")
	void saveWithImages() {
		Post saved = postRepository.save(new Post("title", "content", author, List.of("key1", "key2", "key3")));
		entityManager.flush();
		entityManager.clear();

		Post found = postRepository.findById(saved.getId()).orElseThrow();

		assertThat(found.getImages()).extracting(PostImage::getImageKey).containsExactly("key1", "key2", "key3");
	}

	@Test
	@DisplayName("작성자 없는 게시글")
	void saveWithoutAuthor() {
		assertThatThrownBy(() -> postRepository.save(new Post("title", "content", null, List.of())))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	@DisplayName("목록 최신순 정렬")
	void findAllByOrderByIdDesc() {
		postRepository.save(new Post("title1", "content1", author, List.of()));
		postRepository.save(new Post("title2", "content2", author, List.of()));
		postRepository.save(new Post("title3", "content3", author, List.of()));

		Page<Post> firstPage = postRepository.findAllByOrderByIdDesc(PageRequest.of(0, 2));
		Page<Post> secondPage = postRepository.findAllByOrderByIdDesc(PageRequest.of(1, 2));

		assertThat(firstPage.getContent()).extracting(Post::getTitle).containsExactly("title3", "title2");
		assertThat(secondPage.getContent()).extracting(Post::getTitle).containsExactly("title1");
		assertThat(firstPage.getTotalElements()).isEqualTo(3);
		assertThat(firstPage.getTotalPages()).isEqualTo(2);
	}

}
