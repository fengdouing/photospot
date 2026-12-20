package com.photospot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.photospot.entity.Spot;
import com.photospot.vo.SpotCardVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/** 机位表 Mapper */
@Mapper
public interface SpotMapper extends BaseMapper<Spot> {

    @Select("""
            SELECT s.id AS id, s.creator_id AS creatorId, s.name AS name, s.city AS city, s.province AS province, s.theme AS theme,
                   s.lat AS lat, s.lng AS lng, s.privacy AS privacy, s.photo_count AS photoCount,
                   s.best_time AS bestTime, s.best_season AS bestSeason, s.orientation AS orientation,
                   s.difficulty AS difficulty, s.access AS access, s.tips AS tips,
                   a.object_key AS coverKey
            FROM spot s
            LEFT JOIN asset a ON a.id = s.cover_asset_id
            WHERE s.deleted_at IS NULL AND s.status = 1
              AND (#{city} IS NULL OR s.city = #{city})
              AND (#{theme} IS NULL OR s.theme = #{theme})
            ORDER BY s.photo_count DESC, s.id DESC
            LIMIT #{limit}
            """)
    List<SpotCardVO> selectCards(@Param("city") String city, @Param("theme") String theme, @Param("limit") int limit);

    @Update("UPDATE spot SET photo_count = GREATEST(photo_count + #{delta}, 0) WHERE id = #{id}")
    int addPhotoCount(@Param("id") Long id, @Param("delta") int delta);

    @Update("UPDATE spot SET deleted_at = NOW(3), status = 2 WHERE id = #{id} AND creator_id = #{creatorId} AND deleted_at IS NULL")
    int softDelete(@Param("id") Long id, @Param("creatorId") Long creatorId);
}
