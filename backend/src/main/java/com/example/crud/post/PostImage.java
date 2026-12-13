package com.example.crud.post;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class PostImage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Post post;

	@Column(nullable = false)
	private String imageKey;

	protected PostImage() {
	}

	PostImage(Post post, String imageKey) {
		this.post = post;
		this.imageKey = imageKey;
	}

	public String getImageKey() {
		return imageKey;
	}

}
