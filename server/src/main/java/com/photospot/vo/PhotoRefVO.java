package com.photospot.vo;

/** 参考作品（机位规划卡片里的小缩略图） */
public class PhotoRefVO {

    /** 作品 id */
    private Long photoId;
    /** 作品标题 */
    private String title;
    /** 封面地址，如 /files/demo3.jpg */
    private String coverUrl;

    public Long getPhotoId() { return photoId; }
    public void setPhotoId(Long photoId) { this.photoId = photoId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
}