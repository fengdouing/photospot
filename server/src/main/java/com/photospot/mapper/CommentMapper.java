package com.photospot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.photospot.entity.Comment;
import com.photospot.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 评论表 Mapper */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("""
            SELECT c.id AS id, c.user_id AS userId, u.nickname AS nickname, u.avatar_url AS avatarUrl,
                   c.parent_id AS parentId, c.content AS content, c.like_count AS likeCount,
                   c.reply_count AS replyCount, c.created_at AS createdAt
            FROM comment c
            LEFT JOIN user u ON u.id = c.user_id
            WHERE c.photo_id = #{photoId} AND c.status = 1
            ORDER BY c.created_at DESC, c.id DESC
            LIMIT #{limit}
            """)
    List<CommentVO> listByPhoto(@Param("photoId") Long photoId, @Param("limit") int limit);
}
