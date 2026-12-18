package com.photospot.vo;

/** 作品组图中的一张图 */
public class PhotoImageVO {

    /** 资产 id */
    private Long assetId;
    /** 图片地址 */
    private String url;

    public PhotoImageVO() {}
    public PhotoImageVO(Long assetId, String url) {
        this.assetId = assetId;
        this.url = url;
    }

    public Long getAssetId() { return assetId; }
    public void setAssetId(Long assetId) { this.assetId = assetId; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

}
