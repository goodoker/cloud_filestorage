package ru.nelology.diplom.cloud_filestorage.dto;

import lombok.Data;

@Data
public class LoginRequest {

    private String login;

    private String password;
}

