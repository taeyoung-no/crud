package com.example.crud.global.security;

import com.example.crud.global.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class InvalidRefreshTokenException extends BusinessException {

	public InvalidRefreshTokenException() {
		super(HttpStatus.UNAUTHORIZED, "유효하지 않은 리프레시 토큰");
	}

}
