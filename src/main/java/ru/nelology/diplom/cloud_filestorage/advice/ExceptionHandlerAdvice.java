package ru.nelology.diplom.cloud_filestorage.advice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.nelology.diplom.cloud_filestorage.dto.ErrorResponse;
import ru.nelology.diplom.cloud_filestorage.exception.InvalidInputParameterException;
import ru.nelology.diplom.cloud_filestorage.exception.OperationSystemInputOutputException;
import ru.nelology.diplom.cloud_filestorage.exception.WrongHashException;

import java.io.FileNotFoundException;


@ControllerAdvice
public class ExceptionHandlerAdvice {

    private static final Logger logger = LoggerFactory.getLogger(ExceptionHandlerAdvice.class);

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handlerIllegalStateException(IllegalStateException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage());
        logger.error(e.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handlerAuthenticationException(AuthenticationException e){
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage());
        logger.error(e.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handlerMethodArgumentNotValidException(MethodArgumentNotValidException e){
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage());
        logger.error(e.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidInputParameterException.class)
    public ResponseEntity<ErrorResponse> handlerInvalidInputParameterException(InvalidInputParameterException e){
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage());
        logger.error(e.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(WrongHashException.class)
    public ResponseEntity<ErrorResponse> handlerWrongHashException(WrongHashException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage());
        logger.error(e.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlerFileNotFoundException(FileNotFoundException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage());
        logger.error(e.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(OperationSystemInputOutputException.class)
    public ResponseEntity<ErrorResponse> handlerOSSecurityException(OperationSystemInputOutputException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage());
        logger.error(e.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handlerRuntimeException(RuntimeException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage());
        logger.error(e.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handlerException(RuntimeException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage());
        logger.error(e.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}