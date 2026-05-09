package com.giteck.banksphere.shared.exception;
import org.springframework.http.HttpStatus;
public class BusinessException extends RuntimeException{ private final HttpStatus status; public BusinessException(String m){this(m,HttpStatus.UNPROCESSABLE_ENTITY);} public BusinessException(String m,HttpStatus s){super(m);status=s;} public HttpStatus getStatus(){return status;} }
