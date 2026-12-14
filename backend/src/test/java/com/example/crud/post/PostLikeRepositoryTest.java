package com.example.crud.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.crud.user.User;
import com.example.crud.user.UserRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class PostLikeRepositoryTest {

	@Autowired
	private PostLikeRepository postLikeRepository;

	@Autowired
	private PostRepository postRepository;

	@Autowired
	private UserRepository userRepository;

	private User user;
	private Post post;

	@BeforeEach
	void savePostAndUser() {
		user = userRepository.save(new User("username", "qwer1234"));
		post = postRepository.save(new Post("title", "content", user, List.of()));
	}

	@Test
	@DisplayName("좋아요 중복")
	void likeIsUnique() {
		postLikeRepository.save(new PostLike(post, user));

		assertThatThrownBy(() -> postLikeRepository.save(new PostLike(post, user)))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	@DisplayName("좋아요 여부 확인")
	void existsByPostIdAndUserId() {
		User other = userRepository.save(new User("username2", "qwer1234"));
		postLikeRepository.save(new PostLike(post, user));

		assertThat(postLikeRepository.existsByPostIdAndUserId(post.getId(), user.getId())).isTrue();
		assertThat(postLikeRepository.existsByPostIdAndUserId(post.getId(), other.getId())).isFalse();
	}

	@Test
	@DisplayName("특정 게시글 좋아요만 삭제")
	void deleteAllByPostId() {
		User other = userRepository.save(new User("username2", "qwer1234"));
		Post otherPost = postRepository.save(new Post("title2", "content2", user, List.of()));
		postLikeRepository.save(new PostLike(post, user));
		postLikeRepository.save(new PostLike(post, other));
		postLikeRepository.save(new PostLike(otherPost, user));

		postLikeRepository.deleteAllByPostId(post.getId());

		assertThat(postLikeRepository.existsByPostIdAndUserId(post.getId(), user.getId())).isFalse();
		assertThat(postLikeRepository.existsByPostIdAndUserId(post.getId(), other.getId())).isFalse();
		assertThat(postLikeRepository.existsByPostIdAndUserId(otherPost.getId(), user.getId())).isTrue();
	}

}
