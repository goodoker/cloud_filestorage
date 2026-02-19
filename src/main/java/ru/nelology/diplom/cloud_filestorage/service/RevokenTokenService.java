package ru.nelology.diplom.cloud_filestorage.service;

public interface RevokenTokenService {
    boolean isTokenRevoked(String token);
    void saveRevokedToken(String token);
}
