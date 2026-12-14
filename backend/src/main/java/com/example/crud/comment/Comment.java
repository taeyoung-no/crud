package com.example.crud.comment;

import com.example.crud.post.Post;
import com.example.crud.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class Comment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Post post;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private User author;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String content;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	protected Comment() {
	}

	public Comment(Post post, User author, String content) {
		this.post = post;
		this.author = author;
		this.content = content;
		this.createdAt = LocalDateTime.now();
	}

	public void update(String content) {
		this.content = content;
	}

	public boolean isWrittenBy(Long userId) {
		return author.getId().equals(userId);
	}

	public boolean belongsTo(Long postId) {
		return post.getId().equals(postId);
	}

	public Long getId() {
		return id;
	}

	public User getAuthor() {
		return author;
	}

	public String getContent() {
		return content;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

}
