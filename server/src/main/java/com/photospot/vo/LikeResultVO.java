package com.photospot.vo;

/** 点赞结果 */
public class LikeResultVO {

    /** 是否已点赞 */
    private Boolean liked;
    /** 最新点赞数 */
    private Integer likeCount;

    public LikeResultVO() {}
    public LikeResultVO(Boolean liked, Integer likeCount) {
        this.liked = liked;
        this.likeCount = likeCount;
    }

    public Boolean getLiked() { return liked; }
    public void setLiked(Boolean liked) { this.liked = liked; }

    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }

}
