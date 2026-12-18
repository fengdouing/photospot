package com.photospot.vo;

/** 作者简要信息 */
public class AuthorVO {

    /** 作者 id */
    private Long id;
    /** 昵称 */
    private String nickname;
    /** 头像 */
    private String avatarUrl;
    /** 当前用户是否已关注 */
    private Boolean following;

    public AuthorVO() {}
    public AuthorVO(Long id, String nickname, String avatarUrl, Boolean following) {
        this.id = id;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.following = following;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public Boolean getFollowing() { return following; }
    public void setFollowing(Boolean following) { this.following = following; }

}
