package com.example.crud.comment;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.crud.post.Post;
import com.example.crud.post.PostRepository;
import com.example.crud.user.User;
import com.example.crud.user.UserRepository;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class CommentRepositoryTest {

	@Autowired
	private CommentRepository commentRepository;

	@Autowired
	private PostRepository postRepository;

	@Autowired
	private UserRepository userRepository;

	@Test
	@DisplayName("특정 게시글 댓글 작성 시각 오름차순 정렬")
	void findAllByPostIdOrderByIdAsc() {
		User user = userRepository.save(new User("username", "qwer1234"));
		Post post = postRepository.save(new Post("title", "content", user, List.of()));
		Post otherPost = postRepository.save(new Post("title2", "content2", user, List.of()));
		commentRepository.save(new Comment(post, user, "comment1"));
		commentRepository.save(new Comment(otherPost, user, "other"));
		commentRepository.save(new Comment(post, user, "comment2"));

		List<Comment> comments = commentRepository.findAllByPostIdOrderByIdAsc(post.getId());

		assertThat(comments).extracting(Comment::getContent).containsExactly("comment1", "comment2");
	}

	@Test
	@DisplayName("특정 게시글 댓글만 삭제")
	void deleteAllByPostId() {
		User user = userRepository.save(new User("username", "qwer1234"));
		Post post = postRepository.save(new Post("title", "content", user, List.of()));
		Post otherPost = postRepository.save(new Post("title2", "content2", user, List.of()));
		commentRepository.save(new Comment(post, user, "comment1"));
		commentRepository.save(new Comment(post, user, "comment2"));
		commentRepository.save(new Comment(otherPost, user, "other"));

		commentRepository.deleteAllByPostId(post.getId());

		assertThat(commentRepository.findAllByPostIdOrderByIdAsc(post.getId())).isEmpty();
		assertThat(commentRepository.findAllByPostIdOrderByIdAsc(otherPost.getId()))
				.extracting(Comment::getContent).containsExactly("other");
	}

}
