package ru.nelology.diplom.cloud_filestorage.exception;

public class WrongHashException extends RuntimeException{
    public WrongHashException(String message) {
        super(message);
    }
}
