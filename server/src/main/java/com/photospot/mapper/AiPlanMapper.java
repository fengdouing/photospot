package com.photospot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.photospot.entity.AiPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/** ai_plan 表 Mapper：除了基础 CRUD，多一个「采纳」的更新 */
@Mapper
public interface AiPlanMapper extends BaseMapper<AiPlan> {

    /** 把规划标记为已采纳（只能改自己的记录） */
    @Update("UPDATE ai_plan SET accepted = 1 WHERE id = #{id} AND user_id = #{userId}")
    int markAccepted(@Param("id") Long id, @Param("userId") Long userId);
}