package com.xkcoding.upload.controller;

import cn.hutool.core.lang.Dict;
import com.qiniu.http.Response;
import com.xkcoding.upload.service.IQiNiuService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UploadControllerTest {

    private Path tempDirectory;

    @BeforeEach
    void createTestDirectory() throws IOException {
        tempDirectory = Path.of("target", "upload-security-tests", UUID.randomUUID().toString()).toAbsolutePath();
        Files.createDirectories(tempDirectory);
    }

    @AfterEach
    void removeTestDirectory() throws IOException {
        try (Stream<Path> paths = Files.walk(tempDirectory)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }

    @Test
    void localUploadCannotEscapeOrOverwriteOutsideTheConfiguredDirectory() throws Exception {
        Path uploadDirectory = Files.createDirectory(tempDirectory.resolve("uploads"));
        Path outsideFile = tempDirectory.resolve("outside.txt");
        Files.writeString(outsideFile, "keep this file");

        UploadController controller = controller(mock(IQiNiuService.class), uploadDirectory);
        MockMultipartFile upload = new MockMultipartFile("file", "../../outside.txt", "text/plain", "uploaded".getBytes());

        Dict result = controller.local(upload);

        assertEquals(200, result.getInt("code"));
        Dict data = (Dict) result.get("data");
        Path savedFile = Path.of(data.getStr("filePath")).toAbsolutePath().normalize();
        assertEquals(uploadDirectory.toAbsolutePath().normalize(), savedFile.getParent());
        assertTrue(Files.isRegularFile(savedFile));
        assertEquals("uploaded", Files.readString(savedFile));
        assertEquals("keep this file", Files.readString(outsideFile));
    }

    @Test
    void cloudUploadTemporaryFileIsDeletedWhenTheCloudServiceFails() throws Exception {
        Path uploadDirectory = tempDirectory.resolve("uploads");
        AtomicReference<Path> temporaryFile = new AtomicReference<>();
        IQiNiuService cloudService = mock(IQiNiuService.class);
        doAnswer(invocation -> {
            File file = invocation.getArgument(0);
            temporaryFile.set(file.toPath());
            throw new IllegalStateException("simulated cloud failure");
        }).when(cloudService).uploadFile(any(File.class));

        UploadController controller = controller(cloudService, uploadDirectory);
        MockMultipartFile upload = new MockMultipartFile("file", "../../outside.txt", "text/plain", "uploaded".getBytes());

        assertThrows(IllegalStateException.class, () -> controller.yun(upload));

        Path temporaryPath = temporaryFile.get().toAbsolutePath().normalize();
        assertEquals(uploadDirectory.toAbsolutePath().normalize(), temporaryPath.getParent());
        assertFalse(Files.exists(temporaryPath));
    }

    @Test
    void cloudUploadTemporaryFileIsDeletedAfterARejectedResponse() throws Exception {
        Path uploadDirectory = tempDirectory.resolve("uploads");
        AtomicReference<Path> temporaryFile = new AtomicReference<>();
        Response rejectedResponse = mock(Response.class);
        when(rejectedResponse.isOK()).thenReturn(false);
        IQiNiuService cloudService = mock(IQiNiuService.class);
        doAnswer(invocation -> {
            File file = invocation.getArgument(0);
            temporaryFile.set(file.toPath());
            return rejectedResponse;
        }).when(cloudService).uploadFile(any(File.class));

        UploadController controller = controller(cloudService, uploadDirectory);
        MockMultipartFile upload = new MockMultipartFile("file", "../../outside.txt", "text/plain", "uploaded".getBytes());

        Dict result = controller.yun(upload);

        assertEquals(500, result.getInt("code"));
        Path temporaryPath = temporaryFile.get().toAbsolutePath().normalize();
        assertEquals(uploadDirectory.toAbsolutePath().normalize(), temporaryPath.getParent());
        assertFalse(Files.exists(temporaryPath));
    }

    @Test
    void cloudUploadTemporaryFileIsDeletedAfterSuccessfulUpload() throws Exception {
        Path uploadDirectory = tempDirectory.resolve("uploads");
        AtomicReference<Path> temporaryFile = new AtomicReference<>();
        Response acceptedResponse = mock(Response.class);
        when(acceptedResponse.isOK()).thenReturn(true);
        when(acceptedResponse.bodyString()).thenReturn("{\"key\":\"uploaded.txt\"}");
        IQiNiuService cloudService = mock(IQiNiuService.class);
        doAnswer(invocation -> {
            File file = invocation.getArgument(0);
            temporaryFile.set(file.toPath());
            return acceptedResponse;
        }).when(cloudService).uploadFile(any(File.class));

        UploadController controller = controller(cloudService, uploadDirectory);
        MockMultipartFile upload = new MockMultipartFile("file", "../../outside.txt", "text/plain", "uploaded".getBytes());

        Dict result = controller.yun(upload);

        assertEquals(200, result.getInt("code"));
        Path temporaryPath = temporaryFile.get().toAbsolutePath().normalize();
        assertEquals(uploadDirectory.toAbsolutePath().normalize(), temporaryPath.getParent());
        assertFalse(Files.exists(temporaryPath));
    }

    private UploadController controller(IQiNiuService cloudService, Path uploadDirectory) {
        UploadController controller = new UploadController(cloudService);
        ReflectionTestUtils.setField(controller, "fileTempPath", uploadDirectory.toString());
        ReflectionTestUtils.setField(controller, "prefix", "https://example.test");
        return controller;
    }
}
