package com.photospot.vo;

/** 摄影师主页 */
public class UserProfileVO {

    /** 用户 id */
    private Long id;
    /** 昵称 */
    private String nickname;
    /** 头像 */
    private String avatarUrl;
    /** 简介 */
    private String bio;
    /** 城市 */
    private String city;
    /** 角色 */
    private String role;
    /** 粉丝数 */
    private Integer followerCount;
    /** 关注数 */
    private Integer followingCount;
    /** 作品数 */
    private Integer photoCount;
    /** 当前用户是否已关注 */
    private Boolean following;
    /** 是否本人主页 */
    private Boolean self;

    public UserProfileVO() {}
    public UserProfileVO(Long id, String nickname, String avatarUrl, String bio, String city, String role, Integer followerCount, Integer followingCount, Integer photoCount, Boolean following, Boolean self) {
        this.id = id;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.city = city;
        this.role = role;
        this.followerCount = followerCount;
        this.followingCount = followingCount;
        this.photoCount = photoCount;
        this.following = following;
        this.self = self;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getFollowerCount() { return followerCount; }
    public void setFollowerCount(Integer followerCount) { this.followerCount = followerCount; }

    public Integer getFollowingCount() { return followingCount; }
    public void setFollowingCount(Integer followingCount) { this.followingCount = followingCount; }

    public Integer getPhotoCount() { return photoCount; }
    public void setPhotoCount(Integer photoCount) { this.photoCount = photoCount; }

    public Boolean getFollowing() { return following; }
    public void setFollowing(Boolean following) { this.following = following; }

    public Boolean getSelf() { return self; }
    public void setSelf(Boolean self) { this.self = self; }

}
