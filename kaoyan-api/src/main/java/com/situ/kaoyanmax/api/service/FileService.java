package com.situ.kaoyanmax.api.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储服务（MinIO）
 */
public interface FileService {

    /**
     * 上传文件，返回可访问的 objectName
     *
     * @param file 文件
     * @param dir  存储目录，如 avatar / material
     * @return objectName（相对路径，需拼接访问）
     */
    String upload(MultipartFile file, String dir);

    /**
     * 获取文件访问 URL（预签名）
     */
    String getAccessUrl(String objectName);
}
