package com.example.crud.comment;

import com.example.crud.post.Post;
import com.example.crud.post.PostNotFoundException;
import com.example.crud.post.PostRepository;
import com.example.crud.user.User;
import com.example.crud.user.UserNotFoundException;
import com.example.crud.user.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {

	private final CommentRepository commentRepository;
	private final PostRepository postRepository;
	private final UserRepository userRepository;

	public CommentService(CommentRepository commentRepository, PostRepository postRepository,
			UserRepository userRepository) {
		this.commentRepository = commentRepository;
		this.postRepository = postRepository;
		this.userRepository = userRepository;
	}

	@Transactional
	public CommentResponse create(Long userId, Long postId, CreateCommentRequest request) {
		Post post = postRepository.findById(postId)
				.orElseThrow(PostNotFoundException::new);
		User author = userRepository.findById(userId)
				.orElseThrow(UserNotFoundException::new);
		return CommentResponse.from(commentRepository.save(new Comment(post, author, request.content())));
	}

	@Transactional
	public CommentResponse update(Long userId, Long postId, Long commentId, UpdateCommentRequest request) {
		Comment comment = commentRepository.findById(commentId)
				.filter(found -> found.belongsTo(postId))
				.orElseThrow(CommentNotFoundException::new);
		if (!comment.isWrittenBy(userId)) {
			throw new NotCommentAuthorException();
		}
		comment.update(request.content());
		return CommentResponse.from(comment);
	}

	@Transactional
	public void delete(Long userId, Long postId, Long commentId) {
		Comment comment = commentRepository.findById(commentId)
				.filter(found -> found.belongsTo(postId))
				.orElseThrow(CommentNotFoundException::new);
		if (!comment.isWrittenBy(userId)) {
			throw new NotCommentAuthorException();
		}
		commentRepository.delete(comment);
	}

	@Transactional(readOnly = true)
	public List<CommentResponse> getComments(Long postId) {
		if (!postRepository.existsById(postId)) {
			throw new PostNotFoundException();
		}
		return commentRepository.findAllByPostIdOrderByIdAsc(postId).stream()
				.map(CommentResponse::from)
				.toList();
	}

}
