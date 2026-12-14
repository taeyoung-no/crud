package com.example.crud.comment;

import com.example.crud.global.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class CommentNotFoundException extends BusinessException {

	public CommentNotFoundException() {
		super(HttpStatus.NOT_FOUND, "그런 댓글은 없는데요");
	}

}
