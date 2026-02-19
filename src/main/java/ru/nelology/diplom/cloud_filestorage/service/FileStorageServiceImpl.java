package ru.nelology.diplom.cloud_filestorage.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;
import ru.nelology.diplom.cloud_filestorage.dto.FileInfo;
import ru.nelology.diplom.cloud_filestorage.dto.FileResponse;
import ru.nelology.diplom.cloud_filestorage.exception.InvalidInputParameterException;
import ru.nelology.diplom.cloud_filestorage.exception.OperationSystemInputOutputException;
import ru.nelology.diplom.cloud_filestorage.exception.WrongHashException;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageServiceImpl.class);

    @Value("${spring.application.defaultMaxFilesLimit}")
    private int defaultMaxLimit;

    private final File rootPath = new File(System.getProperty("user.dir") + "//filestorage");

    public FileStorageServiceImpl() {
        if (!rootPath.exists()) rootPath.mkdir();
    }

    private boolean checkFileExist(File fileToCheck) throws FileNotFoundException {
        if (!fileToCheck.exists()) {
            String message = String.format("Folder or File [%s] not found", fileToCheck);
            throw new FileNotFoundException(message);
        }
        return true;
    }

    public void uploadFile(String filename, MultipartFile file, String hash, String username) throws IOException {
        File userFolder = new File(rootPath, username);
        if (!userFolder.exists()) {
            userFolder.mkdir();
            logger.info("Folder {} created", userFolder);
        }
        File destination = new File(userFolder, filename);
        String calcHash = DigestUtils.md5DigestAsHex(file.getBytes());
        if (hash.equalsIgnoreCase(calcHash)) {
            file.transferTo(destination);
            logger.info("File {} saved in folder {}", filename, userFolder);
        } else {
            String message = String.format("Wrong MD5 hash, expected: [%s], but calculated: [%s]", hash, calcHash);
            logger.error(message);
            throw new WrongHashException(message);
        }
    }

    public FileData downloadFile(String filename, String username) throws FileNotFoundException {
        File userFolder = new File(rootPath, username);
        if (!checkFileExist(userFolder)) {
            userFolder.mkdir();
            logger.info("Folder {} created", userFolder);
        }
        File source = new File(userFolder, filename);
        checkFileExist(source);
        Path path = Path.of(String.valueOf(source));
        byte[] content = null;
        try {
            content = Files.readAllBytes(path);
        } catch (IOException e) {
            String message = String.format("Unable to read file [%s], OS I/O error", filename);
            logger.error(message);
            throw new OperationSystemInputOutputException(message);
        }
        String hash = DigestUtils.md5DigestAsHex(content);
        logger.info("File {} sent to user {}", filename, username);

        // Возвращаем доменный объект вместо DTO
        return new FileData(filename, source.length(), hash, content);
    }

    public boolean deleteFile(String filename, String username) throws FileNotFoundException {
        File userFolder = new File(rootPath, username);
        checkFileExist(userFolder);
        File userFile = new File(userFolder, filename);
        checkFileExist(userFile);
        return userFile.delete();
    }

    public boolean renameFile(String oldName, String newName, String username) throws FileNotFoundException {
        File userFolder = new File(rootPath, username);
        checkFileExist(userFolder);

        File userFileBeforeRenaming = new File(userFolder, oldName);
        File userFileAfterRenaming = new File(userFolder, newName);
        if (userFileAfterRenaming.exists()) {
            String message = String.format("File [%s] already exists", userFileAfterRenaming);
            throw new InvalidInputParameterException(message);
        }
        checkFileExist(userFileBeforeRenaming);
        return userFileBeforeRenaming.renameTo(userFileAfterRenaming);
    }

    public List<FileData> getFileList(String username, int limit) throws FileNotFoundException {
        int lim = (limit == 0) ? defaultMaxLimit : limit;

        File userFolder = new File(rootPath, username);
        checkFileExist(userFolder);
        List<FileData> fileDataList = new ArrayList<>();

        if (userFolder.isDirectory()) {
            File[] files = userFolder.listFiles();
            List<File> fileList = Arrays.stream(files)
                    .limit(lim)
                    .toList();
            for (File file : fileList) {
                String filename = file.getName();
                long size = file.length();
                // Создаем доменный объект с метаданными (без содержимого)
                fileDataList.add(new FileData(filename, size));
            }
        }
        logger.info("Filelist is sent, size {}", fileDataList.size());
        return fileDataList;
    }
}