package com.photospot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.photospot.entity.Follow;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 关注关系 Mapper */
@Mapper
public interface FollowMapper extends BaseMapper<Follow> {

    @Insert("INSERT IGNORE INTO follow(follower_id, followee_id, created_at) " +
            "VALUES(#{followerId}, #{followeeId}, NOW(3))")
    int insertIgnore(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);

    @Delete("DELETE FROM follow WHERE follower_id = #{followerId} AND followee_id = #{followeeId}")
    int deleteFollow(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);

    @Select("SELECT COUNT(*) FROM follow WHERE follower_id = #{followerId} AND followee_id = #{followeeId}")
    int countFollow(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);
}
