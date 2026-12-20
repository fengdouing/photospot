package com.photospot.vo;

import java.math.BigDecimal;

/** 机位卡片 */
public class SpotCardVO {

    /** 机位 id */
    private Long id;
    /** 创建者 user.id（用于判断能否删除） */
    private Long creatorId;
    /** 机位名 */
    private String name;
    /** 城市 */
    private String city;
    /** 省 */
    private String province;
    /** 题材 */
    private String theme;
    /** 纬度（按隐私档脱敏） */
    private BigDecimal lat;
    /** 经度（按隐私档脱敏） */
    private BigDecimal lng;
    /** 0 精确 1 模糊 2 隐藏 */
    private Integer privacy;
    /** 作品数 */
    private Integer photoCount;
    /** 最佳时段 */
    private String bestTime;
    /** 最佳季节 */
    private String bestSeason;
    /** 朝向 */
    private String orientation;
    /** 到达难度 */
    private Integer difficulty;
    /** 到达方式 */
    private String access;
    /** 注意事项 */
    private String tips;
    /** 封面存储路径 */
    private String coverKey;
    /** 封面地址 */
    private String coverUrl;

    public SpotCardVO() {}

    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public SpotCardVO(Long id, String name, String city, String province, String theme, BigDecimal lat, BigDecimal lng, Integer privacy, Integer photoCount, String bestTime, String bestSeason, String orientation, Integer difficulty, String access, String tips, String coverKey, String coverUrl) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.province = province;
        this.theme = theme;
        this.lat = lat;
        this.lng = lng;
        this.privacy = privacy;
        this.photoCount = photoCount;
        this.bestTime = bestTime;
        this.bestSeason = bestSeason;
        this.orientation = orientation;
        this.difficulty = difficulty;
        this.access = access;
        this.tips = tips;
        this.coverKey = coverKey;
        this.coverUrl = coverUrl;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public BigDecimal getLat() { return lat; }
    public void setLat(BigDecimal lat) { this.lat = lat; }

    public BigDecimal getLng() { return lng; }
    public void setLng(BigDecimal lng) { this.lng = lng; }

    public Integer getPrivacy() { return privacy; }
    public void setPrivacy(Integer privacy) { this.privacy = privacy; }

    public Integer getPhotoCount() { return photoCount; }
    public void setPhotoCount(Integer photoCount) { this.photoCount = photoCount; }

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

    public String getCoverKey() { return coverKey; }
    public void setCoverKey(String coverKey) { this.coverKey = coverKey; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

}
