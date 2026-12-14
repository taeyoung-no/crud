package com.example.crud.post;

import com.example.crud.image.Image;
import com.example.crud.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(indexes = @Index(name = "idx_post_created_at", columnList = "createdAt"))
public class Post {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String title;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String content;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private User author;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	@Column(nullable = false)
	private long likeCount;

	@OneToMany(mappedBy = "post")
	@OrderBy("id")
	private List<Image> images = new ArrayList<>();

	protected Post() {
	}

	public Post(String title, String content, User author) {
		this.title = title;
		this.content = content;
		this.author = author;
		this.createdAt = LocalDateTime.now();
	}

	public void update(String title, String content) {
		this.title = title;
		this.content = content;
	}

	public boolean isWrittenBy(Long userId) {
		return author.getId().equals(userId);
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getContent() {
		return content;
	}

	public User getAuthor() {
		return author;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public long getLikeCount() {
		return likeCount;
	}

	public List<Image> getImages() {
		return images;
	}

}
