package com.photospot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 作品表 photo */
@TableName("photo")
public class Photo {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 作者 user.id */
    private Long authorId;
    /** 标题 */
    private String title;
    /** 描述 */
    private String caption;
    /** 封面 asset.id */
    private Long coverAssetId;
    /** 所属机位 spot.id */
    private Long spotId;
    /** 题材 */
    private String theme;
    /** 城市 */
    private String city;
    /** 拍摄时间 */
    private LocalDateTime shotAt;
    /** 机身 gear.id */
    private Long bodyGearId;
    /** 镜头 gear.id */
    private Long lensGearId;
    /** 焦段 mm */
    private Integer focalLen;
    /** 光圈 f 值 */
    private BigDecimal aperture;
    /** 快门 */
    private String shutter;
    /** ISO */
    private Integer iso;
    /** 0 公开 1 仅关注者 2 私密 */
    private Integer privacy;
    /** 0草稿 1待审 2已发布 3驳回 4隐藏 5已删除 */
    private Integer status;
    /** 点赞数（冗余） */
    private Integer likeCount;
    /** 收藏数（冗余） */
    private Integer favCount;
    /** 评论数（冗余） */
    private Integer commentCount;
    /** 浏览数（冗余） */
    private Long viewCount;
    /** 热度分 */
    private Double score;
    /** 完整 EXIF JSON */
    private String exif;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    /** 发布时间 */
    private LocalDateTime publishedAt;
    /** 软删除时间 */
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public Long getCoverAssetId() { return coverAssetId; }
    public void setCoverAssetId(Long coverAssetId) { this.coverAssetId = coverAssetId; }

    public Long getSpotId() { return spotId; }
    public void setSpotId(Long spotId) { this.spotId = spotId; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public LocalDateTime getShotAt() { return shotAt; }
    public void setShotAt(LocalDateTime shotAt) { this.shotAt = shotAt; }

    public Long getBodyGearId() { return bodyGearId; }
    public void setBodyGearId(Long bodyGearId) { this.bodyGearId = bodyGearId; }

    public Long getLensGearId() { return lensGearId; }
    public void setLensGearId(Long lensGearId) { this.lensGearId = lensGearId; }

    public Integer getFocalLen() { return focalLen; }
    public void setFocalLen(Integer focalLen) { this.focalLen = focalLen; }

    public BigDecimal getAperture() { return aperture; }
    public void setAperture(BigDecimal aperture) { this.aperture = aperture; }

    public String getShutter() { return shutter; }
    public void setShutter(String shutter) { this.shutter = shutter; }

    public Integer getIso() { return iso; }
    public void setIso(Integer iso) { this.iso = iso; }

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

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public String getExif() { return exif; }
    public void setExif(String exif) { this.exif = exif; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

}
