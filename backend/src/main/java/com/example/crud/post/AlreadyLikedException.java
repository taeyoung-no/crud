package com.example.crud.post;

import com.example.crud.global.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class AlreadyLikedException extends BusinessException {

	public AlreadyLikedException() {
		super(HttpStatus.CONFLICT, "이미 좋아요 누름");
	}

}
