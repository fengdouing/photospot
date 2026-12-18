package com.photospot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/** 文件表 asset */
@TableName("asset")
public class Asset {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 内容 MD5，去重键 */
    private String md5;
    /** SHA-256 */
    private String sha256;
    /** LOCAL / MINIO / OSS */
    private String storage;
    /** 桶名 */
    private String bucket;
    /** 对象路径，如 files/up/xxx.jpg */
    private String objectKey;
    /** 字节数 */
    private Long size;
    /** MIME 类型 */
    private String mime;
    /** 宽 */
    private Integer width;
    /** 高 */
    private Integer height;
    /** 感知哈希（P1） */
    private Long phash;
    /** 引用次数 */
    private Integer refCount;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMd5() { return md5; }
    public void setMd5(String md5) { this.md5 = md5; }

    public String getSha256() { return sha256; }
    public void setSha256(String sha256) { this.sha256 = sha256; }

    public String getStorage() { return storage; }
    public void setStorage(String storage) { this.storage = storage; }

    public String getBucket() { return bucket; }
    public void setBucket(String bucket) { this.bucket = bucket; }

    public String getObjectKey() { return objectKey; }
    public void setObjectKey(String objectKey) { this.objectKey = objectKey; }

    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }

    public String getMime() { return mime; }
    public void setMime(String mime) { this.mime = mime; }

    public Integer getWidth() { return width; }
    public void setWidth(Integer width) { this.width = width; }

    public Integer getHeight() { return height; }
    public void setHeight(Integer height) { this.height = height; }

    public Long getPhash() { return phash; }
    public void setPhash(Long phash) { this.phash = phash; }

    public Integer getRefCount() { return refCount; }
    public void setRefCount(Integer refCount) { this.refCount = refCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

}
