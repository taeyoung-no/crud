package com.example.crud.image;

import com.example.crud.post.Post;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(indexes = @Index(name = "idx_image_status_changed_at", columnList = "status, statusChangedAt"))
public class Image {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String imageKey;

	@Column(nullable = false)
	private Long ownerId;

	@ManyToOne(fetch = FetchType.LAZY)
	private Post post;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ImageStatus status;

	@Column(nullable = false)
	private LocalDateTime statusChangedAt;

	protected Image() {
	}

	public Image(String imageKey, Long ownerId, LocalDateTime now) {
		this.imageKey = imageKey;
		this.ownerId = ownerId;
		this.status = ImageStatus.PENDING;
		this.statusChangedAt = now;
	}

	public String getImageKey() {
		return imageKey;
	}

}
