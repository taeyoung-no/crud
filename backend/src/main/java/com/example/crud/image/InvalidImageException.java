package com.example.crud.image;

import com.example.crud.global.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class InvalidImageException extends BusinessException {

	public InvalidImageException() {
		super(HttpStatus.BAD_REQUEST, "뭔가 잘못됨");
	}

}
