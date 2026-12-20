package com.photospot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.photospot.entity.Photo;
import com.photospot.vo.MyPhotoVO;
import com.photospot.vo.PhotoCardVO;
import com.photospot.vo.PhotoImageVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/** 作品表 Mapper：单表 CRUD 用 BaseMapper，列表/联表查询手写 SQL */
@Mapper
public interface PhotoMapper extends BaseMapper<Photo> {

    /** 首页最新流：已发布 + 公开 + 未删除 */
    @Select("""
            SELECT p.id AS id, p.title AS title, p.theme AS theme, p.city AS city,
                   p.like_count AS likeCount, p.published_at AS publishedAt,
                   p.author_id AS authorId, u.nickname AS authorName, u.avatar_url AS authorAvatar,
                   p.spot_id AS spotId, s.name AS spotName,
                   a.object_key AS coverKey
            FROM photo p
            LEFT JOIN asset a ON a.id = p.cover_asset_id
            LEFT JOIN user u ON u.id = p.author_id
            LEFT JOIN spot s ON s.id = p.spot_id
            WHERE p.status = 2 AND p.deleted_at IS NULL AND p.privacy = 0
            ORDER BY p.published_at DESC, p.id DESC
            LIMIT #{limit}
            """)
    List<PhotoCardVO> selectLatestCards(@Param("limit") int limit);

    /** 首页搜索：按作品名 / 作者名模糊匹配（仅公开且已发布的作品） */
    @Select("""
            SELECT p.id AS id, p.title AS title, p.theme AS theme, p.city AS city,
                   p.like_count AS likeCount, p.published_at AS publishedAt,
                   p.author_id AS authorId, u.nickname AS authorName, u.avatar_url AS authorAvatar,
                   p.spot_id AS spotId, s.name AS spotName,
                   a.object_key AS coverKey
            FROM photo p
            LEFT JOIN asset a ON a.id = p.cover_asset_id
            LEFT JOIN user u ON u.id = p.author_id
            LEFT JOIN spot s ON s.id = p.spot_id
            WHERE p.status = 2 AND p.deleted_at IS NULL AND p.privacy = 0
              AND (p.title LIKE CONCAT('%', #{keyword}, '%') OR u.nickname LIKE CONCAT('%', #{keyword}, '%'))
            ORDER BY p.published_at DESC, p.id DESC
            LIMIT #{limit}
            """)
    List<PhotoCardVO> selectSearchCards(@Param("keyword") String keyword, @Param("limit") int limit);

    /** 关注流：我关注的人的作品（公开 + 仅关注者可见） */
    @Select("""
            SELECT p.id AS id, p.title AS title, p.theme AS theme, p.city AS city,
                   p.like_count AS likeCount, p.published_at AS publishedAt,
                   p.author_id AS authorId, u.nickname AS authorName, u.avatar_url AS authorAvatar,
                   p.spot_id AS spotId, s.name AS spotName,
                   a.object_key AS coverKey
            FROM photo p
            JOIN follow f ON f.followee_id = p.author_id AND f.follower_id = #{userId}
            LEFT JOIN asset a ON a.id = p.cover_asset_id
            LEFT JOIN user u ON u.id = p.author_id
            LEFT JOIN spot s ON s.id = p.spot_id
            WHERE p.status = 2 AND p.deleted_at IS NULL AND p.privacy IN (0, 1)
            ORDER BY p.published_at DESC, p.id DESC
            LIMIT #{limit}
            """)
    List<PhotoCardVO> selectFollowingCards(@Param("userId") Long userId, @Param("limit") int limit);

    /** 机位详情页的样片墙 */
    @Select("""
            SELECT p.id AS id, p.title AS title, p.theme AS theme, p.city AS city,
                   p.like_count AS likeCount, p.published_at AS publishedAt,
                   p.author_id AS authorId, u.nickname AS authorName, u.avatar_url AS authorAvatar,
                   p.spot_id AS spotId, s.name AS spotName,
                   a.object_key AS coverKey
            FROM photo p
            LEFT JOIN asset a ON a.id = p.cover_asset_id
            LEFT JOIN user u ON u.id = p.author_id
            LEFT JOIN spot s ON s.id = p.spot_id
            WHERE p.spot_id = #{spotId} AND p.status = 2 AND p.deleted_at IS NULL AND p.privacy = 0
            ORDER BY p.published_at DESC, p.id DESC
            LIMIT #{limit}
            """)
    List<PhotoCardVO> selectBySpot(@Param("spotId") Long spotId, @Param("limit") int limit);

    /** 我的作品（含状态） */
    @Select("""
            SELECT p.id AS id, p.title AS title, p.theme AS theme, p.city AS city,
                   p.like_count AS likeCount, p.comment_count AS commentCount, p.status AS status,
                   p.published_at AS publishedAt, a.object_key AS coverKey
            FROM photo p
            LEFT JOIN asset a ON a.id = p.cover_asset_id
            WHERE p.author_id = #{userId} AND p.deleted_at IS NULL
            ORDER BY p.created_at DESC, p.id DESC
            """)
    List<MyPhotoVO> selectMyPhotos(@Param("userId") Long userId);

    /** 作品详情的组图 */
    @Select("""
            SELECT a.id AS assetId, a.object_key AS url
            FROM photo_asset pa
            JOIN asset a ON a.id = pa.asset_id
            WHERE pa.photo_id = #{photoId}
            ORDER BY pa.sort_no ASC, pa.id ASC
            """)
    List<PhotoImageVO> selectImages(@Param("photoId") Long photoId);

    @Insert("INSERT INTO photo_asset(photo_id, asset_id, sort_no, created_at) VALUES(#{photoId}, #{assetId}, #{sortNo}, NOW(3))")
    int insertPhotoAsset(@Param("photoId") Long photoId, @Param("assetId") Long assetId, @Param("sortNo") int sortNo);

    /** 某个作者发布的公开作品（摄影师主页） */
    @Select("""
            SELECT p.id AS id, p.title AS title, p.theme AS theme, p.city AS city,
                   p.like_count AS likeCount, p.published_at AS publishedAt,
                   p.author_id AS authorId, u.nickname AS authorName, u.avatar_url AS authorAvatar,
                   p.spot_id AS spotId, s.name AS spotName,
                   a.object_key AS coverKey
            FROM photo p
            LEFT JOIN asset a ON a.id = p.cover_asset_id
            LEFT JOIN user u ON u.id = p.author_id
            LEFT JOIN spot s ON s.id = p.spot_id
            WHERE p.author_id = #{authorId} AND p.status = 2 AND p.deleted_at IS NULL AND p.privacy = 0
            ORDER BY p.published_at DESC, p.id DESC
            LIMIT #{limit}
            """)
    List<PhotoCardVO> selectByAuthor(@Param("authorId") Long authorId, @Param("limit") int limit);

    @Select("SELECT * FROM photo WHERE id = #{id} AND deleted_at IS NULL")
    Photo findById(@Param("id") Long id);

    @Update("UPDATE photo SET like_count = GREATEST(like_count + #{delta}, 0) WHERE id = #{id}")
    int addLikeCount(@Param("id") Long id, @Param("delta") int delta);

    @Select("SELECT like_count FROM photo WHERE id = #{id}")
    Integer selectLikeCount(@Param("id") Long id);

    @Update("UPDATE photo SET comment_count = comment_count + 1 WHERE id = #{id}")
    int addCommentCount(@Param("id") Long id);

    @Update("UPDATE photo SET view_count = view_count + 1 WHERE id = #{id}")
    int incView(@Param("id") Long id);

    @Update("UPDATE photo SET deleted_at = NOW(3), status = 5 WHERE id = #{id} AND author_id = #{authorId} AND deleted_at IS NULL")
    int softDelete(@Param("id") Long id, @Param("authorId") Long authorId);
}
