package com.photospot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.photospot.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/** 用户表 Mapper */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM user WHERE username = #{username} AND deleted_at IS NULL LIMIT 1")
    User findByUsername(@Param("username") String username);

    @Update("UPDATE user SET photo_count = GREATEST(photo_count + #{delta}, 0) WHERE id = #{id}")
    int addPhotoCount(@Param("id") Long id, @Param("delta") int delta);

    @Update("UPDATE user SET follower_count = GREATEST(follower_count + #{delta}, 0) WHERE id = #{id}")
    int addFollowerCount(@Param("id") Long id, @Param("delta") int delta);

    @Update("UPDATE user SET following_count = GREATEST(following_count + #{delta}, 0) WHERE id = #{id}")
    int addFollowingCount(@Param("id") Long id, @Param("delta") int delta);
}
