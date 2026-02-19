package ru.nelology.diplom.cloud_filestorage.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.nelology.diplom.cloud_filestorage.dto.FileInfo;
import ru.nelology.diplom.cloud_filestorage.dto.FileResponse;
import ru.nelology.diplom.cloud_filestorage.dto.RenameRequest;
import ru.nelology.diplom.cloud_filestorage.exception.OperationSystemInputOutputException;
import ru.nelology.diplom.cloud_filestorage.service.FileStorageService;
import ru.nelology.diplom.cloud_filestorage.service.FileData; // Новый класс доменной модели

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cloud")
public class FileStorageController {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageController.class);
    private final FileStorageService fileStorageService;

    public FileStorageController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/file")
    public ResponseEntity<?> uploadFile(@RequestParam("filename") @Valid @NotEmpty String filename,
                                        @RequestParam("file") @Valid @NotNull MultipartFile file,
                                        @RequestParam("hash") @Valid @NotNull String hash,
                                        Authentication authentication) throws IOException {
        String username = authentication.getName();
        logger.info("Trying to get file {} from user {}", filename, username);
        fileStorageService.uploadFile(filename, file, hash, username);
        logger.info("File {} from user {} uploaded", filename, username);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/file")
    public FileResponse downloadFile(@RequestParam("filename") @Valid @NotNull String filename,
                                     Authentication authentication) throws FileNotFoundException {
        String username = authentication.getName();
        logger.info("User {} is trying to download file {}", username, filename);

        // Получаем доменный объект из сервиса
        FileData fileData = fileStorageService.downloadFile(filename, username);

        // Преобразуем в DTO в контроллере
        return new FileResponse(fileData.getHash(), fileData.getContent());
    }

    @DeleteMapping("/file")
    public ResponseEntity<?> deleteFile(@RequestParam("filename") @Valid @NotEmpty String filename,
                                        Authentication authentication) throws FileNotFoundException {
        String username = authentication.getName();
        logger.info("User {} is trying to delete file {}", username, filename);
        if (fileStorageService.deleteFile(filename, username)) {
            logger.info("File {} deleted by user {}", filename, username);
            return ResponseEntity.ok().build();
        } else {
            String message = String.format("Unable to delete file: [%s], OS Security error", filename);
            logger.error(message);
            throw new OperationSystemInputOutputException(message);
        }
    }

    @PutMapping("/file")
    public ResponseEntity<?> renameFile(@RequestParam("filename") @Valid @NotEmpty String filename,
                                        @RequestBody @Valid RenameRequest renameRequest,
                                        Authentication authentication) throws FileNotFoundException {
        String username = authentication.getName();
        String newFilename = renameRequest.getName();
        logger.info("User {} is trying to rename file {} to {}", username, filename, newFilename);
        if (fileStorageService.renameFile(filename, newFilename, username)) {
            logger.info("User {} renamed file {} to {}", username, filename, newFilename);
            return ResponseEntity.ok().build();
        } else {
            String message = String.format("Unable to rename file: [%s], OS Security error", filename);
            logger.error(message);
            throw new OperationSystemInputOutputException(message);
        }
    }

    @GetMapping("/list")
    public List<FileInfo> getFiles(Authentication authentication,
                                   @RequestParam(value = "limit", defaultValue = "0") int limit) throws IOException {
        String username = authentication.getName();
        logger.info("User {} is trying to get filelist, limit {}", username, limit);

        // Получаем список доменных объектов из сервиса
        List<FileData> fileDataList = fileStorageService.getFileList(username, limit);

        // Преобразуем в DTO в контроллере
        return fileDataList.stream()
                .map(fd -> new FileInfo(fd.getFilename(), fd.getSize()))
                .collect(Collectors.toList());
    }
}