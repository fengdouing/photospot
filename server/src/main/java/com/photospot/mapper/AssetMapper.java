package com.photospot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.photospot.entity.Asset;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/** 文件表 Mapper */
@Mapper
public interface AssetMapper extends BaseMapper<Asset> {

    @Select("SELECT * FROM asset WHERE md5 = #{md5} LIMIT 1")
    Asset findByMd5(@Param("md5") String md5);

    @Update("UPDATE asset SET ref_count = GREATEST(ref_count + #{delta}, 0) WHERE id = #{id}")
    int addRefCount(@Param("id") Long id, @Param("delta") int delta);
}
