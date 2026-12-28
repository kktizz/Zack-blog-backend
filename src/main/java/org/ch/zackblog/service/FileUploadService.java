package org.ch.zackblog.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {
    // 上传文件, 返回文件路径
    String upload(MultipartFile file);
    //MultipartFile提供方法：
    //getOriginalFilename() 获取原始文件名
    //getSize() 获取文件大小
    //isEmpty() 判断文件是否为空
    //getContentType() 获取文件内容类型
    //getInputStream() 获取文件输入流
    //getBytes() 获取文件字节数组
    //getSubmittedFileName() 获取提交的文件名
    //transferTo() 转移文件到指定路径
}
