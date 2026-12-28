package org.ch.zackblog.service.impl;

import org.ch.zackblog.service.FileUploadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Value("${app.upload-dir}")
    private String uploadDir;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final long MAX_REQUEST_SIZE = 100 * 1024 * 1024;

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            ".jpg", "image/jpeg",
            ".jpeg", "image/jpeg",
            ".png", "image/png",
            ".webp", "image/webp",
            ".gif", "image/gif",
            ".mp4", "video/mp4",
            ".webm", "video/webm"
    );

    @Override
    public String upload(MultipartFile file) {

        //1. 检查文件是否为空
        if (file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "上传文件不能为空"
                );
        }
        //2.获取文件原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null ||
                !originalFilename.contains(".")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "文件名称不合法"
                );
        }

        //3.提取文件后缀
        String suffix = originalFilename.substring(
                originalFilename.lastIndexOf(".")
        ).toLowerCase(Locale.ROOT);

        //4.检验文件格式
        String contentType = ALLOWED_TYPES.get(suffix);
        if (contentType == null ||
                !contentType.equals(file.getContentType())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "文件格式不支持"
                );
        }

        //5. 检查文件大小是否超过最大限制
        long maxSize = contentType.startsWith("image")
                ? MAX_FILE_SIZE : MAX_REQUEST_SIZE;
        if (file.getSize() > maxSize) {
            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "文件大小超过最大限制"
                );
        }

        //6.生成唯一文件名
        String fileName = UUID.randomUUID() + suffix;

        //7.获取文件保存路径
        Path directory = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path target = directory.resolve(fileName);

        try {
            //8.创建目录并保存文件
            Files.createDirectories(directory);
            file.transferTo(target);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "文件上传失败", e);
        }
        //9.返回文件访问路径
        return "/uploads/" + fileName;

    }
}
