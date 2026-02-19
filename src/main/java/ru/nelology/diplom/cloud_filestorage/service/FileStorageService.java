package ru.nelology.diplom.cloud_filestorage.service;

import org.springframework.web.multipart.MultipartFile;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

public interface FileStorageService {
    void uploadFile(String filename, MultipartFile file, String hash, String username) throws IOException;
    FileData downloadFile(String filename, String username) throws FileNotFoundException, RuntimeException;
    boolean deleteFile(String filename, String username) throws FileNotFoundException;
    boolean renameFile(String oldName, String newName, String username) throws FileNotFoundException;
    List<FileData> getFileList(String username, int limit) throws FileNotFoundException;
}