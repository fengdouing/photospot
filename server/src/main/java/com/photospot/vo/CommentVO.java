package com.photospot.vo;

import java.time.LocalDateTime;

/** 评论 */
public class CommentVO {

    /** 评论 id */
    private Long id;
    /** 评论者 id */
    private Long userId;
    /** 评论者昵称 */
    private String nickname;
    /** 评论者头像 */
    private String avatarUrl;
    /** 回复的根评论 */
    private Long parentId;
    /** 内容 */
    private String content;
    /** 点赞数 */
    private Integer likeCount;
    /** 回复数 */
    private Integer replyCount;
    /** 时间 */
    private LocalDateTime createdAt;

    public CommentVO() {}
    public CommentVO(Long id, Long userId, String nickname, String avatarUrl, Long parentId, String content, Integer likeCount, Integer replyCount, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.parentId = parentId;
        this.content = content;
        this.likeCount = likeCount;
        this.replyCount = replyCount;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }

    public Integer getReplyCount() { return replyCount; }
    public void setReplyCount(Integer replyCount) { this.replyCount = replyCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

}
