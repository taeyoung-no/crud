package com.example.crud.user;

import com.example.crud.global.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class DuplicateUsernameException extends BusinessException {

	public DuplicateUsernameException() {
		super(HttpStatus.CONFLICT, "username 중복임");
	}

}
