package com.photospot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 机位表 spot */
@TableName("spot")
public class Spot {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 机位名 */
    private String name;
    /** 创建者 user.id */
    private Long creatorId;
    /** 省 */
    private String province;
    /** 市 */
    private String city;
    /** WGS-84 纬度 */
    private BigDecimal lat;
    /** WGS-84 经度 */
    private BigDecimal lng;
    /** geohash 12 位 */
    private String geohash;
    /** 0 精确 1 模糊（默认） 2 隐藏 */
    private Integer privacy;
    /** 主打题材 */
    private String theme;
    /** 最佳时段 */
    private String bestTime;
    /** 最佳季节 */
    private String bestSeason;
    /** 朝向 */
    private String orientation;
    /** 到达难度 1~5 */
    private Integer difficulty;
    /** 到达方式 */
    private String access;
    /** 注意事项 */
    private String tips;
    /** 封面 asset.id */
    private Long coverAssetId;
    /** 作品数（冗余） */
    private Integer photoCount;
    /** 收藏数（冗余） */
    private Integer favCount;
    /** 0 待审 1 正常 2 下架 */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public BigDecimal getLat() { return lat; }
    public void setLat(BigDecimal lat) { this.lat = lat; }

    public BigDecimal getLng() { return lng; }
    public void setLng(BigDecimal lng) { this.lng = lng; }

    public String getGeohash() { return geohash; }
    public void setGeohash(String geohash) { this.geohash = geohash; }

    public Integer getPrivacy() { return privacy; }
    public void setPrivacy(Integer privacy) { this.privacy = privacy; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getBestTime() { return bestTime; }
    public void setBestTime(String bestTime) { this.bestTime = bestTime; }

    public String getBestSeason() { return bestSeason; }
    public void setBestSeason(String bestSeason) { this.bestSeason = bestSeason; }

    public String getOrientation() { return orientation; }
    public void setOrientation(String orientation) { this.orientation = orientation; }

    public Integer getDifficulty() { return difficulty; }
    public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }

    public String getAccess() { return access; }
    public void setAccess(String access) { this.access = access; }

    public String getTips() { return tips; }
    public void setTips(String tips) { this.tips = tips; }

    public Long getCoverAssetId() { return coverAssetId; }
    public void setCoverAssetId(Long coverAssetId) { this.coverAssetId = coverAssetId; }

    public Integer getPhotoCount() { return photoCount; }
    public void setPhotoCount(Integer photoCount) { this.photoCount = photoCount; }

    public Integer getFavCount() { return favCount; }
    public void setFavCount(Integer favCount) { this.favCount = favCount; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

}
