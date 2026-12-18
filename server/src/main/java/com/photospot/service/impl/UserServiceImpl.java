package com.photospot.service.impl;

import com.photospot.common.BizException;
import com.photospot.common.ErrorCode;
import com.photospot.dto.ProfileUpdateReq;
import com.photospot.entity.User;
import com.photospot.mapper.FollowMapper;
import com.photospot.mapper.UserMapper;
import com.photospot.service.UserService;
import com.photospot.vo.FollowResultVO;
import com.photospot.vo.UserMeVO;
import com.photospot.vo.UserProfileVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 用户服务实现 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final FollowMapper followMapper;

    public UserServiceImpl(UserMapper userMapper, FollowMapper followMapper) {
        this.userMapper = userMapper;
        this.followMapper = followMapper;
    }

    @Override
    public UserProfileVO profile(Long id, Long currentUserId) {
        User u = userMapper.selectById(id);
        if (u == null || u.getDeletedAt() != null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        UserProfileVO vo = new UserProfileVO();
        vo.setId(u.getId());
        vo.setNickname(u.getNickname());
        vo.setAvatarUrl(u.getAvatarUrl());
        vo.setBio(u.getBio());
        vo.setCity(u.getCity());
        vo.setRole(u.getRole());
        vo.setFollowerCount(u.getFollowerCount());
        vo.setFollowingCount(u.getFollowingCount());
        vo.setPhotoCount(u.getPhotoCount());
        vo.setFollowing(currentUserId != null && followMapper.countFollow(currentUserId, id) > 0);
        vo.setSelf(currentUserId != null && currentUserId.equals(id));
        return vo;
    }

    @Override
    public UserMeVO updateMe(Long userId, ProfileUpdateReq req) {
        User u = userMapper.selectById(userId);
        if (u == null || u.getDeletedAt() != null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        if (req.nickname() != null && !req.nickname().isBlank()) u.setNickname(req.nickname().trim());
        if (req.bio() != null) u.setBio(req.bio().trim());
        if (req.city() != null) u.setCity(req.city().trim());
        if (req.avatarUrl() != null) u.setAvatarUrl(req.avatarUrl().trim());
        userMapper.updateById(u);
        UserMeVO vo = new UserMeVO();
        vo.setId(u.getId());
        vo.setUsername(u.getUsername());
        vo.setNickname(u.getNickname());
        vo.setAvatarUrl(u.getAvatarUrl());
        vo.setBio(u.getBio());
        vo.setCity(u.getCity());
        vo.setRole(u.getRole());
        vo.setFollowerCount(u.getFollowerCount());
        vo.setFollowingCount(u.getFollowingCount());
        vo.setPhotoCount(u.getPhotoCount());
        return vo;
    }

    @Override
    @Transactional
    public FollowResultVO follow(Long userId, Long targetId) {
        if (userId.equals(targetId)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "不能关注自己");
        }
        User target = userMapper.selectById(targetId);
        if (target == null || target.getDeletedAt() != null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        int inserted = followMapper.insertIgnore(userId, targetId);
        if (inserted > 0) {
            userMapper.addFollowerCount(targetId, 1);
            userMapper.addFollowingCount(userId, 1);
        }
        User fresh = userMapper.selectById(targetId);
        return new FollowResultVO(true, fresh.getFollowerCount());
    }

    @Override
    @Transactional
    public FollowResultVO unfollow(Long userId, Long targetId) {
        int deleted = followMapper.deleteFollow(userId, targetId);
        if (deleted > 0) {
            userMapper.addFollowerCount(targetId, -1);
            userMapper.addFollowingCount(userId, -1);
        }
        User fresh = userMapper.selectById(targetId);
        return new FollowResultVO(false, fresh == null ? 0 : fresh.getFollowerCount());
    }
}
