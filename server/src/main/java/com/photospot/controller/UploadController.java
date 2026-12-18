package com.photospot.controller;

import com.photospot.common.Result;
import com.photospot.security.AuthRequired;
import com.photospot.security.UserContext;
import com.photospot.service.UploadService;
import com.photospot.vo.UploadVO;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** 图片上传接口 */
@RestController
@RequestMapping("/api/v1")
public class UploadController {

    private final UploadService uploadService;

    public UploadController(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    @AuthRequired
    @PostMapping(value = "/uploads", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<UploadVO> upload(@RequestParam("file") MultipartFile file) {
        UserContext.require();
        return Result.ok(uploadService.upload(file));
    }
}
