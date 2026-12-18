package com.photospot.vo;

import java.time.LocalDateTime;

/** 我的作品 */
public class MyPhotoVO {

    /** 作品 id */
    private Long id;
    /** 标题 */
    private String title;
    /** 题材 */
    private String theme;
    /** 城市 */
    private String city;
    /** 点赞数 */
    private Integer likeCount;
    /** 评论数 */
    private Integer commentCount;
    /** 状态 2 已发布 */
    private Integer status;
    /** 存储路径 */
    private String coverKey;
    /** 封面地址 */
    private String coverUrl;
    /** 发布时间 */
    private LocalDateTime publishedAt;

    public MyPhotoVO() {}
    public MyPhotoVO(Long id, String title, String theme, String city, Integer likeCount, Integer commentCount, Integer status, String coverKey, String coverUrl, LocalDateTime publishedAt) {
        this.id = id;
        this.title = title;
        this.theme = theme;
        this.city = city;
        this.likeCount = likeCount;
        this.commentCount = commentCount;
        this.status = status;
        this.coverKey = coverKey;
        this.coverUrl = coverUrl;
        this.publishedAt = publishedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }

    public Integer getCommentCount() { return commentCount; }
    public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getCoverKey() { return coverKey; }
    public void setCoverKey(String coverKey) { this.coverKey = coverKey; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

}
