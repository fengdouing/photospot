package com.photospot.vo;

import java.util.List;

/** 机位详情：机位信息 + 样片墙 */
public class SpotDetailVO extends SpotCardVO {

    private List<PhotoCardVO> photos;

    public List<PhotoCardVO> getPhotos() { return photos; }
    public void setPhotos(List<PhotoCardVO> photos) { this.photos = photos; }
}
