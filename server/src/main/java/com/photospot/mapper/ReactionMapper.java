package com.photospot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.photospot.entity.Reaction;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 点赞/收藏表 Mapper：唯一索引 + INSERT IGNORE 实现幂等 */
@Mapper
public interface ReactionMapper extends BaseMapper<Reaction> {

    @Insert("INSERT IGNORE INTO reaction(user_id, target_type, target_id, type, created_at) " +
            "VALUES(#{userId}, #{targetType}, #{targetId}, #{type}, NOW(3))")
    int insertIgnore(@Param("userId") Long userId, @Param("targetType") String targetType,
                     @Param("targetId") Long targetId, @Param("type") String type);

    @Delete("DELETE FROM reaction WHERE user_id = #{userId} AND target_type = #{targetType} " +
            "AND target_id = #{targetId} AND type = #{type}")
    int deleteReaction(@Param("userId") Long userId, @Param("targetType") String targetType,
                       @Param("targetId") Long targetId, @Param("type") String type);

    @Select("SELECT COUNT(*) FROM reaction WHERE user_id = #{userId} AND target_type = #{targetType} " +
            "AND target_id = #{targetId} AND type = #{type}")
    int exists(@Param("userId") Long userId, @Param("targetType") String targetType,
               @Param("targetId") Long targetId, @Param("type") String type);
}
