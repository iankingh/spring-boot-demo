package com.xkcoding.upload.controller;

import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.qiniu.http.Response;
import com.xkcoding.upload.service.IQiNiuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * <p>
 * 文件上传 Controller
 * </p>
 *
 * @author yangkai.shen
 * @date Created in 2018-11-06 16:33
 */
@RestController
@Slf4j
@RequestMapping("/upload")
public class UploadController {
    @Value("${spring.servlet.multipart.location}")
    private String fileTempPath;

    @Value("${qiniu.prefix}")
    private String prefix;

    private final IQiNiuService qiNiuService;

    @Autowired
    public UploadController(IQiNiuService qiNiuService) {
        this.qiNiuService = qiNiuService;
    }

    @PostMapping(value = "/local", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Dict local(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Dict.create().set("code", 400).set("message", "文件内容为空");
        }
        String fileName = file.getOriginalFilename();
        Path localFilePath = null;
        boolean uploaded = false;
        try {
            localFilePath = createTemporaryUploadFile(fileName);
            file.transferTo(localFilePath.toFile());
            uploaded = true;
        } catch (IOException e) {
            log.error("【文件上传至本地】失败，绝对路径：{}", localFilePath, e);
            return Dict.create().set("code", 500).set("message", "文件上传失败");
        } finally {
            if (!uploaded && localFilePath != null) {
                deleteTemporaryFile(localFilePath);
            }
        }

        log.info("【文件上传至本地】绝对路径：{}", localFilePath);
        return Dict.create().set("code", 200).set("message", "上传成功").set("data", Dict.create().set("fileName", fileName).set("filePath", localFilePath.toString()));
    }

    @PostMapping(value = "/yun", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Dict yun(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Dict.create().set("code", 400).set("message", "文件内容为空");
        }
        String fileName = file.getOriginalFilename();
        Path localFilePath = null;
        try {
            localFilePath = createTemporaryUploadFile(fileName);
            file.transferTo(localFilePath.toFile());
            Response response = qiNiuService.uploadFile(localFilePath.toFile());
            if (response.isOK()) {
                JSONObject jsonObject = JSONUtil.parseObj(response.bodyString());

                String yunFileName = jsonObject.getStr("key");
                String yunFilePath = StrUtil.appendIfMissing(prefix, "/") + yunFileName;

                log.info("【文件上传至七牛云】绝对路径：{}", yunFilePath);
                return Dict.create().set("code", 200).set("message", "上传成功").set("data", Dict.create().set("fileName", yunFileName).set("filePath", yunFilePath));
            } else {
                log.error("【文件上传至七牛云】失败，{}", JSONUtil.toJsonStr(response));
                return Dict.create().set("code", 500).set("message", "文件上传失败");
            }
        } catch (IOException e) {
            log.error("【文件上传至七牛云】失败，绝对路径：{}", localFilePath);
            return Dict.create().set("code", 500).set("message", "文件上传失败");
        } finally {
            if (localFilePath != null) {
                deleteTemporaryFile(localFilePath);
            }
        }
    }

    private Path createTemporaryUploadFile(String originalFilename) throws IOException {
        Path temporaryDirectory = Path.of(fileTempPath).toAbsolutePath().normalize();
        Files.createDirectories(temporaryDirectory);
        return Files.createTempFile(temporaryDirectory, "upload-", safeExtension(originalFilename));
    }

    private String safeExtension(String originalFilename) {
        if (originalFilename == null) {
            return ".upload";
        }
        int separator = Math.max(originalFilename.lastIndexOf('/'), originalFilename.lastIndexOf('\\'));
        int extensionStart = originalFilename.lastIndexOf('.');
        if (extensionStart <= separator || extensionStart == originalFilename.length() - 1) {
            return ".upload";
        }
        String extension = originalFilename.substring(extensionStart);
        return extension.matches("\\.[A-Za-z0-9]{1,10}") ? extension : ".upload";
    }

    private void deleteTemporaryFile(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            log.warn("【清理上传临时文件】失败，路径：{}", file, e);
        }
    }
}
