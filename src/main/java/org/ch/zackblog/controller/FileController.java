package org.ch.zackblog.controller;

import lombok.RequiredArgsConstructor;
import org.ch.zackblog.service.FileUploadService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {

    private final FileUploadService fileUploadService;

    @PostMapping("/upload")
    public Map<String, Object> upload(
            @RequestParam("file") MultipartFile file){

        String url = fileUploadService.upload(file);
        return Map.of(
                "code", 200,
                "msg", "上传成功",
                "url", url
        );
    }

}
