package ru.nelology.diplom.cloud_filestorage.dto;

import java.util.concurrent.atomic.AtomicInteger;

public class ErrorResponse {

    private static AtomicInteger idCounter = new AtomicInteger(0);

    private int id;

    private String message;

    public ErrorResponse(String message) {
        this.id = ErrorResponse.idCounter.incrementAndGet();
        this.message = message;
    }

    public ErrorResponse(){}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "{" +
                "id=" + id +
                ", message='" + message +
                "\'}";
    }
}
