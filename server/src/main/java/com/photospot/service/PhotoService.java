package com.photospot.service;

import com.photospot.dto.CommentCreateReq;
import com.photospot.dto.PhotoCreateReq;
import com.photospot.vo.CommentVO;
import com.photospot.vo.LikeResultVO;
import com.photospot.vo.MyPhotoVO;
import com.photospot.vo.PhotoCardVO;
import com.photospot.vo.PhotoDetailVO;

import java.util.List;

/** 作品：列表 / 详情 / 发布 / 删除 / 点赞 / 评论 / 我的作品 */
public interface PhotoService {

    List<PhotoCardVO> listLatest(int limit);

    List<PhotoCardVO> listFollowing(Long userId, int limit);

    /** 按作品名 / 作者名模糊搜索（关键词为空时退化为最新流） */
    List<PhotoCardVO> search(String keyword, int limit);
    PhotoDetailVO detail(Long id, Long currentUserId);

    Long create(Long userId, PhotoCreateReq req);

    void delete(Long userId, Long photoId);

    LikeResultVO like(Long userId, Long photoId);

    LikeResultVO unlike(Long userId, Long photoId);

    List<CommentVO> listComments(Long photoId, int limit);

    Long addComment(Long userId, Long photoId, CommentCreateReq req);

    List<MyPhotoVO> listMine(Long userId);

    List<PhotoCardVO> listByAuthor(Long authorId, int limit);
}
