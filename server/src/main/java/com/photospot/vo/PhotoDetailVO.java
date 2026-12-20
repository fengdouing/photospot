package com.photospot.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** 作品详情 */
public class PhotoDetailVO {

    /** 作品 id */
    private Long id;
    /** 标题 */
    private String title;
    /** 描述 */
    private String caption;
    /** 题材 */
    private String theme;
    /** 城市 */
    private String city;
    /** 拍摄时间 */
    private LocalDateTime shotAt;
    /** 0 公开 1 仅关注者 2 私密 */
    private Integer privacy;
    /** 2 已发布 */
    private Integer status;
    /** 点赞数 */
    private Integer likeCount;
    /** 收藏数 */
    private Integer favCount;
    /** 评论数 */
    private Integer commentCount;
    /** 浏览数 */
    private Long viewCount;
    /** 发布时间 */
    private LocalDateTime publishedAt;
    /** 作者信息 */
    private AuthorVO author;
    /** 所属机位 */
    private SpotBriefVO spot;
    /** 焦段 mm */
    private Integer focalLen;
    /** 光圈 */
    private BigDecimal aperture;
    /** 快门 */
    private String shutter;
    /** ISO */
    private Integer iso;
    /** 封面地址 */
    private String coverUrl;
    /** 组图 */
    private List<PhotoImageVO> images;
    /** 当前用户是否已点赞 */
    private Boolean liked;
    /** 当前用户是否作者 */
    private Boolean isAuthor;
    /** 是否为截图（无拍摄参数） */
    private Boolean screenshot;

    public PhotoDetailVO() {}
    public PhotoDetailVO(Long id, String title, String caption, String theme, String city, LocalDateTime shotAt, Integer privacy, Integer status, Integer likeCount, Integer favCount, Integer commentCount, Long viewCount, LocalDateTime publishedAt, AuthorVO author, SpotBriefVO spot, Integer focalLen, BigDecimal aperture, String shutter, Integer iso, String coverUrl, List<PhotoImageVO> images, Boolean liked, Boolean isAuthor) {
        this.id = id;
        this.title = title;
        this.caption = caption;
        this.theme = theme;
        this.city = city;
        this.shotAt = shotAt;
        this.privacy = privacy;
        this.status = status;
        this.likeCount = likeCount;
        this.favCount = favCount;
        this.commentCount = commentCount;
        this.viewCount = viewCount;
        this.publishedAt = publishedAt;
        this.author = author;
        this.spot = spot;
        this.focalLen = focalLen;
        this.aperture = aperture;
        this.shutter = shutter;
        this.iso = iso;
        this.coverUrl = coverUrl;
        this.images = images;
        this.liked = liked;
        this.isAuthor = isAuthor;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public LocalDateTime getShotAt() { return shotAt; }
    public void setShotAt(LocalDateTime shotAt) { this.shotAt = shotAt; }

    public Integer getPrivacy() { return privacy; }
    public void setPrivacy(Integer privacy) { this.privacy = privacy; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }

    public Integer getFavCount() { return favCount; }
    public void setFavCount(Integer favCount) { this.favCount = favCount; }

    public Integer getCommentCount() { return commentCount; }
    public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }

    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long viewCount) { this.viewCount = viewCount; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public AuthorVO getAuthor() { return author; }
    public void setAuthor(AuthorVO author) { this.author = author; }

    public SpotBriefVO getSpot() { return spot; }
    public void setSpot(SpotBriefVO spot) { this.spot = spot; }

    public Integer getFocalLen() { return focalLen; }
    public void setFocalLen(Integer focalLen) { this.focalLen = focalLen; }

    public BigDecimal getAperture() { return aperture; }
    public void setAperture(BigDecimal aperture) { this.aperture = aperture; }

    public String getShutter() { return shutter; }
    public void setShutter(String shutter) { this.shutter = shutter; }

    public Integer getIso() { return iso; }
    public void setIso(Integer iso) { this.iso = iso; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public List<PhotoImageVO> getImages() { return images; }
    public void setImages(List<PhotoImageVO> images) { this.images = images; }

    public Boolean getLiked() { return liked; }
    public void setLiked(Boolean liked) { this.liked = liked; }

    public Boolean getIsAuthor() { return isAuthor; }
    public void setIsAuthor(Boolean isAuthor) { this.isAuthor = isAuthor; }

    public Boolean getScreenshot() { return screenshot; }
    public void setScreenshot(Boolean screenshot) { this.screenshot = screenshot; }

}
