package com.photospot.service;

import com.photospot.dto.ProfileUpdateReq;
import com.photospot.vo.FollowResultVO;
import com.photospot.vo.UserMeVO;
import com.photospot.vo.UserProfileVO;

/** 用户：主页 / 资料 / 关注 */
public interface UserService {

    UserProfileVO profile(Long id, Long currentUserId);

    UserMeVO updateMe(Long userId, ProfileUpdateReq req);

    FollowResultVO follow(Long userId, Long targetId);

    FollowResultVO unfollow(Long userId, Long targetId);
}
