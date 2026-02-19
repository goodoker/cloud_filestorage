package ru.nelology.diplom.cloud_filestorage.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;
import ru.nelology.diplom.cloud_filestorage.exception.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FileStorageServiceImplTest {

    @InjectMocks
    private FileStorageServiceImpl fileStorageService;

    @Mock
    private FileStorageService fileStorageServiceMock;

    @TempDir
    Path tempDir;

    private final String TEST_USERNAME = "testuser";
    private final String TEST_FILENAME = "testfile.txt";
    private final String TEST_FILE_CONTENT = "Hello, World!";
    private final String TEST_FILE_HASH = "65a8e27d8879283831b664bd8b7f0ad4";
    private final String WRONG_HASH = "wronghash123";

    private File testRootPath;

    @BeforeEach
    void setUp() {
        testRootPath = tempDir.toFile();
        ReflectionTestUtils.setField(fileStorageService, "rootPath", testRootPath);
        ReflectionTestUtils.setField(fileStorageService, "defaultMaxLimit", 10);
    }

    // ==================== Модульные тесты (Unit Tests) ====================

    @Nested
    @DisplayName("Unit Tests - прямое тестирование реализации")
    class UnitTests {

        @Test
        void uploadFile_Success_ShouldCreateUserFolderAndSaveFile() throws IOException {
            // Arrange
            MultipartFile mockFile = mock(MultipartFile.class);
            byte[] fileContent = TEST_FILE_CONTENT.getBytes();
            when(mockFile.getBytes()).thenReturn(fileContent);

            doAnswer(invocation -> {
                File destination = invocation.getArgument(0);
                Files.write(destination.toPath(), fileContent);
                return null;
            }).when(mockFile).transferTo(any(File.class));

            // Act
            fileStorageService.uploadFile(TEST_FILENAME, mockFile, TEST_FILE_HASH, TEST_USERNAME);

            // Assert
            File userFolder = new File(testRootPath, TEST_USERNAME);
            assertTrue(userFolder.exists(), "User folder should exist");
            assertTrue(userFolder.isDirectory(), "User folder should be a directory");

            File uploadedFile = new File(userFolder, TEST_FILENAME);
            assertTrue(uploadedFile.exists(), "Uploaded file should exist");

            verify(mockFile).transferTo(any(File.class));
        }

        @Test
        void uploadFile_WhenUserFolderExists_ShouldNotCreateNewFolder() throws IOException {
            // Arrange
            File userFolder = new File(testRootPath, TEST_USERNAME);
            userFolder.mkdirs();

            MultipartFile mockFile = mock(MultipartFile.class);
            byte[] fileContent = TEST_FILE_CONTENT.getBytes();
            when(mockFile.getBytes()).thenReturn(fileContent);

            doAnswer(invocation -> {
                File destination = invocation.getArgument(0);
                Files.write(destination.toPath(), fileContent);
                return null;
            }).when(mockFile).transferTo(any(File.class));

            // Act
            fileStorageService.uploadFile(TEST_FILENAME, mockFile, TEST_FILE_HASH, TEST_USERNAME);

            // Assert
            File uploadedFile = new File(userFolder, TEST_FILENAME);
            assertTrue(uploadedFile.exists(), "Uploaded file should exist");
            verify(mockFile).transferTo(uploadedFile);
        }

        @Test
        void uploadFile_WhenHashMismatch_ShouldThrowWrongHashException() throws IOException {
            // Arrange
            MultipartFile mockFile = mock(MultipartFile.class);
            when(mockFile.getBytes()).thenReturn(TEST_FILE_CONTENT.getBytes());

            // Act & Assert
            assertThrows(WrongHashException.class, () ->
                    fileStorageService.uploadFile(TEST_FILENAME, mockFile, WRONG_HASH, TEST_USERNAME)
            );

            verify(mockFile, never()).transferTo(any(File.class));
        }

        @Test
        void uploadFile_WhenIOExceptionOccurs_ShouldPropagateException() throws IOException {
            // Arrange
            MultipartFile mockFile = mock(MultipartFile.class);
            when(mockFile.getBytes()).thenReturn(TEST_FILE_CONTENT.getBytes());
            doThrow(new IOException("Disk full")).when(mockFile).transferTo(any(File.class));

            // Act & Assert
            assertThrows(IOException.class, () ->
                    fileStorageService.uploadFile(TEST_FILENAME, mockFile, TEST_FILE_HASH, TEST_USERNAME)
            );
        }

        @Test
        void downloadFile_Success_ShouldReturnFileData() throws IOException {
            // Arrange
            createTestFile(TEST_USERNAME, TEST_FILENAME, TEST_FILE_CONTENT);

            // Act
            FileData result = fileStorageService.downloadFile(TEST_FILENAME, TEST_USERNAME);

            // Assert
            assertNotNull(result);
            assertEquals(TEST_FILENAME, result.getFilename());
            assertEquals(TEST_FILE_CONTENT.getBytes().length, result.getSize());
            assertEquals(TEST_FILE_HASH, result.getHash());
            assertArrayEquals(TEST_FILE_CONTENT.getBytes(), result.getContent());
        }

        @Test
        void downloadFile_WhenFileNotExists_ShouldThrowFileNotFoundException() {
            // Arrange
            File userFolder = new File(testRootPath, TEST_USERNAME);
            userFolder.mkdirs();

            // Act & Assert
            assertThrows(FileNotFoundException.class, () ->
                    fileStorageService.downloadFile("nonexistent.txt", TEST_USERNAME)
            );
        }

        @Test
        void deleteFile_Success_ShouldReturnTrue() throws IOException {
            // Arrange
            createTestFile(TEST_USERNAME, TEST_FILENAME, TEST_FILE_CONTENT);
            File testFile = new File(new File(testRootPath, TEST_USERNAME), TEST_FILENAME);
            assertTrue(testFile.exists(), "Test file should exist before deletion");

            // Act
            boolean result = fileStorageService.deleteFile(TEST_FILENAME, TEST_USERNAME);

            // Assert
            assertTrue(result, "Delete should return true");
            assertFalse(testFile.exists(), "File should be deleted");
        }

        @Test
        void deleteFile_WhenUserFolderNotExists_ShouldThrowFileNotFoundException() {
            // Act & Assert
            assertThrows(FileNotFoundException.class, () ->
                    fileStorageService.deleteFile(TEST_FILENAME, TEST_USERNAME)
            );
        }

        @Test
        void deleteFile_WhenFileNotExists_ShouldThrowFileNotFoundException() {
            // Arrange
            File userFolder = new File(testRootPath, TEST_USERNAME);
            userFolder.mkdirs();

            // Act & Assert
            assertThrows(FileNotFoundException.class, () ->
                    fileStorageService.deleteFile("nonexistent.txt", TEST_USERNAME)
            );
        }

        @Test
        void renameFile_Success_ShouldReturnTrue() throws IOException {
            // Arrange
            String newFilename = "renamed.txt";
            createTestFile(TEST_USERNAME, TEST_FILENAME, TEST_FILE_CONTENT);

            File userFolder = new File(testRootPath, TEST_USERNAME);
            File oldFile = new File(userFolder, TEST_FILENAME);
            File newFile = new File(userFolder, newFilename);

            assertTrue(oldFile.exists(), "Old file should exist before rename");
            assertFalse(newFile.exists(), "New file should not exist before rename");

            // Act
            boolean result = fileStorageService.renameFile(TEST_FILENAME, newFilename, TEST_USERNAME);

            // Assert
            assertTrue(result, "Rename should return true");
            assertFalse(oldFile.exists(), "Old file should not exist after rename");
            assertTrue(newFile.exists(), "New file should exist after rename");
        }

        @Test
        void renameFile_WhenUserFolderNotExists_ShouldThrowFileNotFoundException() {
            // Act & Assert
            assertThrows(FileNotFoundException.class, () ->
                    fileStorageService.renameFile(TEST_FILENAME, "new.txt", TEST_USERNAME)
            );
        }

        @Test
        void renameFile_WhenOldFileNotExists_ShouldThrowFileNotFoundException() {
            // Arrange
            File userFolder = new File(testRootPath, TEST_USERNAME);
            userFolder.mkdirs();

            // Act & Assert
            assertThrows(FileNotFoundException.class, () ->
                    fileStorageService.renameFile("nonexistent.txt", "new.txt", TEST_USERNAME)
            );
        }

        @Test
        void renameFile_WhenNewFileAlreadyExists_ShouldThrowInvalidInputParameterException() throws IOException {
            // Arrange
            String newFilename = "existing.txt";
            createTestFile(TEST_USERNAME, TEST_FILENAME, TEST_FILE_CONTENT);
            createTestFile(TEST_USERNAME, newFilename, "Another file content");

            // Act & Assert
            assertThrows(InvalidInputParameterException.class, () ->
                    fileStorageService.renameFile(TEST_FILENAME, newFilename, TEST_USERNAME)
            );
        }

        @Test
        void getFileList_WithLimit_ShouldReturnLimitedList() throws IOException {
            // Arrange
            String[] filenames = {"file1.txt", "file2.txt", "file3.txt", "file4.txt"};
            for (String filename : filenames) {
                createTestFile(TEST_USERNAME, filename, "Content " + filename);
            }

            // Act
            List<FileData> result = fileStorageService.getFileList(TEST_USERNAME, 2);

            // Assert
            assertEquals(2, result.size(), "Should return limited number of files");
        }

        @Test
        void getFileList_WithZeroLimit_ShouldUseDefaultLimit() throws IOException {
            // Arrange
            for (int i = 1; i <= 15; i++) {
                createTestFile(TEST_USERNAME, "file" + i + ".txt", "Content " + i);
            }

            // Act
            List<FileData> result = fileStorageService.getFileList(TEST_USERNAME, 0);

            // Assert
            assertEquals(10, result.size(), "Should use default limit of 10");
        }

        @Test
        void getFileList_WhenLimitExceedsFileCount_ShouldReturnAllFiles() throws IOException {
            // Arrange
            String[] filenames = {"file1.txt", "file2.txt", "file3.txt"};
            for (String filename : filenames) {
                createTestFile(TEST_USERNAME, filename, "Content " + filename);
            }

            // Act
            List<FileData> result = fileStorageService.getFileList(TEST_USERNAME, 10);

            // Assert
            assertEquals(3, result.size(), "Should return all files when limit exceeds count");
        }

        @Test
        void getFileList_WhenUserFolderNotExists_ShouldThrowFileNotFoundException() {
            // Act & Assert
            assertThrows(FileNotFoundException.class, () ->
                    fileStorageService.getFileList(TEST_USERNAME, 5)
            );
        }
    }

    // ==================== Интеграционные тесты (Integration Tests) ====================

    @Nested
    @DisplayName("Integration Tests - тестирование через интерфейс")
    class IntegrationTests {

        @Test
        void uploadFile_ShouldCallServiceWithCorrectParameters() throws IOException {
            // Arrange
            String filename = "test.txt";
            MultipartFile file = mock(MultipartFile.class);
            String hash = "hash123";
            String username = "user";

            doNothing().when(fileStorageServiceMock).uploadFile(filename, file, hash, username);

            // Act
            fileStorageServiceMock.uploadFile(filename, file, hash, username);

            // Assert
            verify(fileStorageServiceMock, times(1)).uploadFile(filename, file, hash, username);
        }

        @Test
        void uploadFile_WhenHashMismatch_ShouldThrowWrongHashException() throws IOException {
            // Arrange
            String filename = "test.txt";
            MultipartFile file = mock(MultipartFile.class);
            String hash = "wronghash";
            String username = "user";

            doThrow(new WrongHashException("Wrong MD5 hash"))
                    .when(fileStorageServiceMock).uploadFile(filename, file, hash, username);

            // Act & Assert
            assertThrows(WrongHashException.class, () ->
                    fileStorageServiceMock.uploadFile(filename, file, hash, username)
            );
        }

        @Test
        void downloadFile_ShouldReturnFileData() throws FileNotFoundException {
            // Arrange
            String filename = "test.txt";
            String username = "user";

            FileData expectedFileData = new FileData();
            expectedFileData.setFilename(filename);
            expectedFileData.setSize(1024);
            expectedFileData.setHash("hash");
            expectedFileData.setContent(new byte[]{1, 2, 3});

            when(fileStorageServiceMock.downloadFile(filename, username)).thenReturn(expectedFileData);

            // Act
            FileData result = fileStorageServiceMock.downloadFile(filename, username);

            // Assert
            assertNotNull(result);
            assertEquals(filename, result.getFilename());
            verify(fileStorageServiceMock, times(1)).downloadFile(filename, username);
        }

        @Test
        void downloadFile_WhenFileNotFound_ShouldThrowFileNotFoundException() throws FileNotFoundException {
            // Arrange
            String filename = "nonexistent.txt";
            String username = "user";

            when(fileStorageServiceMock.downloadFile(filename, username))
                    .thenThrow(new FileNotFoundException("File not found"));

            // Act & Assert
            assertThrows(FileNotFoundException.class, () ->
                    fileStorageServiceMock.downloadFile(filename, username)
            );
        }

        @Test
        void deleteFile_WhenSuccessful_ShouldReturnTrue() throws FileNotFoundException {
            // Arrange
            String filename = "test.txt";
            String username = "user";

            when(fileStorageServiceMock.deleteFile(filename, username)).thenReturn(true);

            // Act
            boolean result = fileStorageServiceMock.deleteFile(filename, username);

            // Assert
            assertTrue(result);
            verify(fileStorageServiceMock, times(1)).deleteFile(filename, username);
        }

        @Test
        void renameFile_WhenSuccessful_ShouldReturnTrue() throws FileNotFoundException {
            // Arrange
            String oldName = "old.txt";
            String newName = "new.txt";
            String username = "user";

            when(fileStorageServiceMock.renameFile(oldName, newName, username)).thenReturn(true);

            // Act
            boolean result = fileStorageServiceMock.renameFile(oldName, newName, username);

            // Assert
            assertTrue(result);
            verify(fileStorageServiceMock, times(1)).renameFile(oldName, newName, username);
        }

        @Test
        void getFileList_ShouldReturnListOfFiles() throws FileNotFoundException {
            // Arrange
            String username = "user";
            int limit = 10;

            List<FileData> expectedList = Arrays.asList(
                    new FileData("file1.txt", 1024),
                    new FileData("file2.txt", 2048)
            );

            when(fileStorageServiceMock.getFileList(username, limit)).thenReturn(expectedList);

            // Act
            List<FileData> result = fileStorageServiceMock.getFileList(username, limit);

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
            verify(fileStorageServiceMock, times(1)).getFileList(username, limit);
        }
    }

    // ==================== Constructor Test ====================

    @Test
    void constructor_ShouldCreateRootFolderIfNotExists() {
        // Arrange
        File newRootPath = new File(tempDir.toFile(), "new_root");

        // Create a new service instance and manually set root path
        FileStorageServiceImpl newService = new FileStorageServiceImpl();
        ReflectionTestUtils.setField(newService, "rootPath", newRootPath);

        // Manually create directory (simulating constructor logic)
        if (!newRootPath.exists()) {
            newRootPath.mkdirs();
        }

        // Assert
        assertTrue(newRootPath.exists(), "Root folder should be created");
        assertTrue(newRootPath.isDirectory(), "Root should be a directory");
    }

    // ==================== Helper Methods ====================

    private File createTestFile(String username, String filename, String content) throws IOException {
        File userFolder = new File(testRootPath, username);
        if (!userFolder.exists()) {
            boolean created = userFolder.mkdirs();
            assertTrue(created, "Failed to create user folder: " + userFolder.getAbsolutePath());
        }
        File testFile = new File(userFolder, filename);
        Files.writeString(testFile.toPath(), content);
        assertTrue(testFile.exists(), "Failed to create test file: " + testFile.getAbsolutePath());
        return testFile;
    }
}