package com.photospot.vo;

/** 关注结果 */
public class FollowResultVO {

    /** 是否已关注 */
    private Boolean following;
    /** 被关注者粉丝数 */
    private Integer followerCount;

    public FollowResultVO() {}
    public FollowResultVO(Boolean following, Integer followerCount) {
        this.following = following;
        this.followerCount = followerCount;
    }

    public Boolean getFollowing() { return following; }
    public void setFollowing(Boolean following) { this.following = following; }

    public Integer getFollowerCount() { return followerCount; }
    public void setFollowerCount(Integer followerCount) { this.followerCount = followerCount; }

}
