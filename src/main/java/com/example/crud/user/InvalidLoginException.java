package com.example.crud.user;

import com.example.crud.global.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class InvalidLoginException extends BusinessException {

	public InvalidLoginException() {
		super(HttpStatus.UNAUTHORIZED, "뭔가 잘못 적음");
	}

}
