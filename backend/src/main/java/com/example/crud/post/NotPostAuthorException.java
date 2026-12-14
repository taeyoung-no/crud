package com.example.crud.post;

import com.example.crud.global.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class NotPostAuthorException extends BusinessException {

	public NotPostAuthorException() {
		super(HttpStatus.FORBIDDEN, "자기가 작성한 것만 수정할 수 있음");
	}

}
