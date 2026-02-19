package ru.nelology.diplom.cloud_filestorage.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Доменная модель файла для использования в сервисном слое
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileData {
    private String filename;
    private long size;
    private String hash;
    private byte[] content;

    // Конструктор для метаданных без содержимого
    public FileData(String filename, long size) {
        this.filename = filename;
        this.size = size;
    }
}