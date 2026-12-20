package com.photospot.vo;

import java.math.BigDecimal;

/** 图片 EXIF 中读出的拍摄参数（读取不到时 hasExif=false，各字段为 null） */
public class ExifVO {

    /** 是否读到了可用的曝光参数 */
    private Boolean hasExif;
    /** 焦段 mm */
    private Integer focalLen;
    /** 光圈 f 值 */
    private BigDecimal aperture;
    /** 快门，如 1/250 */
    private String shutter;
    /** ISO */
    private Integer iso;
    /** 拍摄时间 yyyy-MM-dd HH:mm:ss */
    private String shotAt;
    /** 机身（Make + Model） */
    private String camera;
    /** 镜头（若有） */
    private String lens;

    public ExifVO() {}

    public Boolean getHasExif() { return hasExif; }
    public void setHasExif(Boolean hasExif) { this.hasExif = hasExif; }

    public Integer getFocalLen() { return focalLen; }
    public void setFocalLen(Integer focalLen) { this.focalLen = focalLen; }

    public BigDecimal getAperture() { return aperture; }
    public void setAperture(BigDecimal aperture) { this.aperture = aperture; }

    public String getShutter() { return shutter; }
    public void setShutter(String shutter) { this.shutter = shutter; }

    public Integer getIso() { return iso; }
    public void setIso(Integer iso) { this.iso = iso; }

    public String getShotAt() { return shotAt; }
    public void setShotAt(String shotAt) { this.shotAt = shotAt; }

    public String getCamera() { return camera; }
    public void setCamera(String camera) { this.camera = camera; }

    public String getLens() { return lens; }
    public void setLens(String lens) { this.lens = lens; }
}
