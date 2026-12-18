package com.photospot.vo;

import java.time.LocalDateTime;

/** 作品卡片（列表页） */
public class PhotoCardVO {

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
    /** 存储路径（内部字段） */
    private String coverKey;
    /** 可直接访问的地址 */
    private String coverUrl;
    /** 发布时间 */
    private LocalDateTime publishedAt;
    /** 作者 id */
    private Long authorId;
    /** 作者昵称 */
    private String authorName;
    /** 作者头像 */
    private String authorAvatar;
    /** 机位 id */
    private Long spotId;
    /** 机位名 */
    private String spotName;

    public PhotoCardVO() {}
    public PhotoCardVO(Long id, String title, String theme, String city, Integer likeCount, String coverKey, String coverUrl, LocalDateTime publishedAt, Long authorId, String authorName, String authorAvatar, Long spotId, String spotName) {
        this.id = id;
        this.title = title;
        this.theme = theme;
        this.city = city;
        this.likeCount = likeCount;
        this.coverKey = coverKey;
        this.coverUrl = coverUrl;
        this.publishedAt = publishedAt;
        this.authorId = authorId;
        this.authorName = authorName;
        this.authorAvatar = authorAvatar;
        this.spotId = spotId;
        this.spotName = spotName;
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

    public String getCoverKey() { return coverKey; }
    public void setCoverKey(String coverKey) { this.coverKey = coverKey; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorAvatar() { return authorAvatar; }
    public void setAuthorAvatar(String authorAvatar) { this.authorAvatar = authorAvatar; }

    public Long getSpotId() { return spotId; }
    public void setSpotId(Long spotId) { this.spotId = spotId; }

    public String getSpotName() { return spotName; }
    public void setSpotName(String spotName) { this.spotName = spotName; }

}
