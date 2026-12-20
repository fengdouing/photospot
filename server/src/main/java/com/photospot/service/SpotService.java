package com.photospot.service;

import com.photospot.dto.SpotCreateReq;
import com.photospot.vo.SpotCardVO;
import com.photospot.vo.SpotDetailVO;

import java.util.List;

/** 机位：列表 / 详情 / 新建 / 删除 */
public interface SpotService {

    List<SpotCardVO> list(String city, String theme, int limit);

    SpotDetailVO detail(Long id);

    void delete(Long userId, Long spotId);

    Long create(Long userId, SpotCreateReq req);
}
