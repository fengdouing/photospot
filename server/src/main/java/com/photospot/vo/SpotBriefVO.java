package com.photospot.vo;

/** 作品详情里的机位简要信息 */
public class SpotBriefVO {

    /** 机位 id */
    private Long id;
    /** 机位名 */
    private String name;
    /** 城市 */
    private String city;

    public SpotBriefVO() {}
    public SpotBriefVO(Long id, String name, String city) {
        this.id = id;
        this.name = name;
        this.city = city;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

}
