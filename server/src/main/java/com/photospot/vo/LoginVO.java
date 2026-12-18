package com.photospot.vo;

/** 登录结果 */
public class LoginVO {

    /** JWT */
    private String token;
    /** Bearer */
    private String tokenType;
    /** 过期秒数 */
    private Long expiresIn;
    /** 用户信息 */
    private UserMeVO user;

    public LoginVO() {}
    public LoginVO(String token, String tokenType, Long expiresIn, UserMeVO user) {
        this.token = token;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }

    public Long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(Long expiresIn) { this.expiresIn = expiresIn; }

    public UserMeVO getUser() { return user; }
    public void setUser(UserMeVO user) { this.user = user; }

}
