package com.mokitoWithRest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class BookServiceExceptionHandler extends RuntimeException{
	
	private HttpStatus httpStatus;
	
	public BookServiceExceptionHandler(String message,HttpStatus httpStatus) {
		super(message);
		this.httpStatus=httpStatus;
	}

	public HttpStatus getHttpStatus() {
		return httpStatus;
	}
	

}
