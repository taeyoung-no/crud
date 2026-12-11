package com.example.crud.post;

import com.example.crud.global.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class PostNotFoundException extends BusinessException {

	public PostNotFoundException() {
		super(HttpStatus.NOT_FOUND, "그런 게시글은 없는데요");
	}

}
