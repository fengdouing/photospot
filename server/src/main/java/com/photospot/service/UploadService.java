package com.photospot.service;

import com.photospot.vo.UploadVO;
import org.springframework.web.multipart.MultipartFile;

/** 图片上传（MVP 存本地目录，按 MD5 去重） */
public interface UploadService {

    UploadVO upload(MultipartFile file);
}
