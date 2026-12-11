package com.example.crud.user;

import com.example.crud.global.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class UserNotFoundException extends BusinessException {

	public UserNotFoundException() {
		super(HttpStatus.NOT_FOUND, "그런 회원은 없는데요");
	}

}
