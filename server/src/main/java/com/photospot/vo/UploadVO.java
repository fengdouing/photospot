package com.photospot.vo;

/** 上传结果 */
public class UploadVO {

    /** 资产 id */
    private Long assetId;
    /** 可访问地址 */
    private String url;
    /** 宽 */
    private Integer width;
    /** 高 */
    private Integer height;
    /** MD5 */
    private String md5;

    public UploadVO() {}
    public UploadVO(Long assetId, String url, Integer width, Integer height, String md5) {
        this.assetId = assetId;
        this.url = url;
        this.width = width;
        this.height = height;
        this.md5 = md5;
    }

    public Long getAssetId() { return assetId; }
    public void setAssetId(Long assetId) { this.assetId = assetId; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public Integer getWidth() { return width; }
    public void setWidth(Integer width) { this.width = width; }

    public Integer getHeight() { return height; }
    public void setHeight(Integer height) { this.height = height; }

    public String getMd5() { return md5; }
    public void setMd5(String md5) { this.md5 = md5; }

}
