package com.photospot.service.impl;

import com.photospot.common.BizException;
import com.photospot.common.ErrorCode;
import com.photospot.dto.CommentCreateReq;
import com.photospot.dto.PhotoCreateReq;
import com.photospot.entity.Asset;
import com.photospot.entity.Comment;
import com.photospot.entity.Photo;
import com.photospot.entity.Spot;
import com.photospot.entity.User;
import com.photospot.mapper.AssetMapper;
import com.photospot.mapper.CommentMapper;
import com.photospot.mapper.FollowMapper;
import com.photospot.mapper.PhotoMapper;
import com.photospot.mapper.ReactionMapper;
import com.photospot.mapper.SpotMapper;
import com.photospot.mapper.UserMapper;
import com.photospot.service.PhotoService;
import com.photospot.vo.AuthorVO;
import com.photospot.vo.CommentVO;
import com.photospot.vo.LikeResultVO;
import com.photospot.vo.MyPhotoVO;
import com.photospot.vo.PhotoCardVO;
import com.photospot.vo.PhotoDetailVO;
import com.photospot.vo.PhotoImageVO;
import com.photospot.vo.SpotBriefVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/** 作品服务实现 */
@Service
public class PhotoServiceImpl implements PhotoService {

    private final PhotoMapper photoMapper;
    private final AssetMapper assetMapper;
    private final UserMapper userMapper;
    private final SpotMapper spotMapper;
    private final ReactionMapper reactionMapper;
    private final CommentMapper commentMapper;
    private final FollowMapper followMapper;

    public PhotoServiceImpl(PhotoMapper photoMapper, AssetMapper assetMapper, UserMapper userMapper,
                            SpotMapper spotMapper, ReactionMapper reactionMapper,
                            CommentMapper commentMapper, FollowMapper followMapper) {
        this.photoMapper = photoMapper;
        this.assetMapper = assetMapper;
        this.userMapper = userMapper;
        this.spotMapper = spotMapper;
        this.reactionMapper = reactionMapper;
        this.commentMapper = commentMapper;
        this.followMapper = followMapper;
    }

    private static String toUrl(String key) {
        if (key == null || key.isBlank()) return null;
        if (key.startsWith("http") || key.startsWith("/")) return key;
        return "/" + key;
    }

    @Override
    public List<PhotoCardVO> listLatest(int limit) {
        List<PhotoCardVO> list = photoMapper.selectLatestCards(limit);
        for (PhotoCardVO vo : list) {
            vo.setCoverUrl(toUrl(vo.getCoverKey()));
        }
        return list;
    }

    @Override
    public List<PhotoCardVO> listFollowing(Long userId, int limit) {
        List<PhotoCardVO> list = photoMapper.selectFollowingCards(userId, limit);
        for (PhotoCardVO vo : list) {
            vo.setCoverUrl(toUrl(vo.getCoverKey()));
        }
        return list;
    }

    /** 关键词里的 % _ \\ 需要转义，避免被当成 LIKE 通配符 */
    private static String escapeLike(String keyword) {
        return keyword.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    @Override
    public List<PhotoCardVO> search(String keyword, int limit) {
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.isEmpty()) {
            return listLatest(limit);
        }
        List<PhotoCardVO> list = photoMapper.selectSearchCards(escapeLike(kw), limit);
        for (PhotoCardVO vo : list) {
            vo.setCoverUrl(toUrl(vo.getCoverKey()));
        }
        return list;
    }

    @Override
    public PhotoDetailVO detail(Long id, Long currentUserId) {
        Photo p = photoMapper.findById(id);
        if (p == null) {
            throw new BizException(ErrorCode.PHOTO_NOT_FOUND);
        }
        boolean isAuthor = currentUserId != null && currentUserId.equals(p.getAuthorId());
        if (p.getPrivacy() != null && p.getPrivacy() == 2 && !isAuthor) {
            throw new BizException(ErrorCode.PHOTO_FORBIDDEN, "该作品仅作者可见");
        }
        if (p.getPrivacy() != null && p.getPrivacy() == 1 && !isAuthor) {
            boolean following = currentUserId != null && followMapper.countFollow(currentUserId, p.getAuthorId()) > 0;
            if (!following) {
                throw new BizException(ErrorCode.PHOTO_FORBIDDEN, "该作品仅关注者可见");
            }
        }
        photoMapper.incView(id);

        PhotoDetailVO vo = new PhotoDetailVO();
        vo.setId(p.getId());
        vo.setTitle(p.getTitle());
        vo.setCaption(p.getCaption());
        vo.setTheme(p.getTheme());
        vo.setCity(p.getCity());
        vo.setShotAt(p.getShotAt());
        vo.setPrivacy(p.getPrivacy());
        vo.setStatus(p.getStatus());
        vo.setLikeCount(p.getLikeCount());
        vo.setFavCount(p.getFavCount());
        vo.setCommentCount(p.getCommentCount());
        vo.setViewCount(p.getViewCount());
        vo.setPublishedAt(p.getPublishedAt());
        vo.setFocalLen(p.getFocalLen());
        vo.setAperture(p.getAperture());
        vo.setShutter(p.getShutter());
        vo.setIso(p.getIso());
        vo.setLiked(currentUserId != null && reactionMapper.exists(currentUserId, "PHOTO", id, "LIKE") > 0);
        vo.setIsAuthor(isAuthor);
        vo.setScreenshot(p.getExif() != null && p.getExif().contains("\"screenshot\""));

        if (p.getCoverAssetId() != null) {
            Asset cover = assetMapper.selectById(p.getCoverAssetId());
            if (cover != null) {
                vo.setCoverUrl(toUrl(cover.getObjectKey()));
            }
        }
        List<PhotoImageVO> images = new ArrayList<>(photoMapper.selectImages(id));
        for (PhotoImageVO img : images) {
            img.setUrl(toUrl(img.getUrl()));
        }
        vo.setImages(images);

        User author = userMapper.selectById(p.getAuthorId());
        if (author != null) {
            AuthorVO a = new AuthorVO();
            a.setId(author.getId());
            a.setNickname(author.getNickname());
            a.setAvatarUrl(author.getAvatarUrl());
            a.setFollowing(currentUserId != null && followMapper.countFollow(currentUserId, author.getId()) > 0);
            vo.setAuthor(a);
        }
        if (p.getSpotId() != null) {
            Spot s = spotMapper.selectById(p.getSpotId());
            if (s != null) {
                SpotBriefVO sb = new SpotBriefVO();
                sb.setId(s.getId());
                sb.setName(s.getName());
                sb.setCity(s.getCity());
                vo.setSpot(sb);
            }
        }
        return vo;
    }

    @Override
    @Transactional
    public Long create(Long userId, PhotoCreateReq req) {
        List<Long> assetIds = req.assetIds() == null ? new ArrayList<>() : new ArrayList<>(req.assetIds());
        Long coverId = req.coverAssetId() != null ? req.coverAssetId() : (assetIds.isEmpty() ? null : assetIds.get(0));
        if (coverId == null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "请至少上传一张图片");
        }
        LinkedHashSet<Long> ordered = new LinkedHashSet<>();
        ordered.add(coverId);
        ordered.addAll(assetIds);
        for (Long aid : ordered) {
            if (assetMapper.selectById(aid) == null) {
                throw new BizException(ErrorCode.BAD_REQUEST, "图片不存在");
            }
        }
        if (req.spotId() != null && spotMapper.selectById(req.spotId()) == null) {
            throw new BizException(ErrorCode.SPOT_NOT_FOUND);
        }

        Photo p = new Photo();
        p.setAuthorId(userId);
        p.setTitle(req.title().trim());
        p.setCaption(req.caption());
        p.setCoverAssetId(coverId);
        p.setSpotId(req.spotId());
        p.setTheme(req.theme());
        p.setCity(req.city());
        p.setShotAt(req.shotAt());
        p.setFocalLen(req.focalLen());
        p.setAperture(req.aperture());
        p.setShutter(req.shutter());
        p.setIso(req.iso());
        if (Boolean.TRUE.equals(req.screenshot())) {
            p.setExif("{\"screenshot\":true}");
        }
        int privacy = req.privacy() == null ? 0 : Math.max(0, Math.min(2, req.privacy()));
        p.setPrivacy(privacy);
        p.setStatus(2);
        p.setLikeCount(0);
        p.setFavCount(0);
        p.setCommentCount(0);
        p.setViewCount(0L);
        p.setScore(0.0);
        p.setPublishedAt(LocalDateTime.now());
        photoMapper.insert(p);

        int sort = 0;
        for (Long aid : ordered) {
            photoMapper.insertPhotoAsset(p.getId(), aid, sort++);
            assetMapper.addRefCount(aid, 1);
        }
        userMapper.addPhotoCount(userId, 1);
        if (p.getSpotId() != null) {
            spotMapper.addPhotoCount(p.getSpotId(), 1);
        }
        return p.getId();
    }

    @Override
    @Transactional
    public void delete(Long userId, Long photoId) {
        Photo p = photoMapper.findById(photoId);
        if (p == null) {
            throw new BizException(ErrorCode.PHOTO_NOT_FOUND);
        }
        if (!p.getAuthorId().equals(userId)) {
            throw new BizException(ErrorCode.PHOTO_FORBIDDEN);
        }
        int n = photoMapper.softDelete(photoId, userId);
        if (n > 0) {
            userMapper.addPhotoCount(userId, -1);
            if (p.getSpotId() != null) {
                spotMapper.addPhotoCount(p.getSpotId(), -1);
            }
        }
    }

    @Override
    @Transactional
    public LikeResultVO like(Long userId, Long photoId) {
        Photo p = photoMapper.findById(photoId);
        if (p == null) {
            throw new BizException(ErrorCode.PHOTO_NOT_FOUND);
        }
        int inserted = reactionMapper.insertIgnore(userId, "PHOTO", photoId, "LIKE");
        if (inserted > 0) {
            photoMapper.addLikeCount(photoId, 1);
        }
        Integer latest = photoMapper.selectLikeCount(photoId);
        return new LikeResultVO(true, latest == null ? 0 : latest);
    }

    @Override
    @Transactional
    public LikeResultVO unlike(Long userId, Long photoId) {
        int deleted = reactionMapper.deleteReaction(userId, "PHOTO", photoId, "LIKE");
        if (deleted > 0) {
            photoMapper.addLikeCount(photoId, -1);
        }
        Integer latest = photoMapper.selectLikeCount(photoId);
        return new LikeResultVO(false, latest == null ? 0 : latest);
    }

    @Override
    public List<CommentVO> listComments(Long photoId, int limit) {
        Photo p = photoMapper.findById(photoId);
        if (p == null) {
            throw new BizException(ErrorCode.PHOTO_NOT_FOUND);
        }
        return commentMapper.listByPhoto(photoId, limit);
    }

    @Override
    @Transactional
    public Long addComment(Long userId, Long photoId, CommentCreateReq req) {
        Photo p = photoMapper.findById(photoId);
        if (p == null) {
            throw new BizException(ErrorCode.PHOTO_NOT_FOUND);
        }
        if (req.parentId() != null) {
            Comment parent = commentMapper.selectById(req.parentId());
            if (parent == null || !photoId.equals(parent.getPhotoId())) {
                throw new BizException(ErrorCode.BAD_REQUEST, "回复的评论不存在");
            }
        }
        Comment c = new Comment();
        c.setPhotoId(photoId);
        c.setUserId(userId);
        c.setParentId(req.parentId());
        c.setContent(req.content().trim());
        c.setLikeCount(0);
        c.setReplyCount(0);
        c.setStatus(1);
        commentMapper.insert(c);
        photoMapper.addCommentCount(photoId);
        return c.getId();
    }

    @Override
    public List<PhotoCardVO> listByAuthor(Long authorId, int limit) {
        List<PhotoCardVO> list = photoMapper.selectByAuthor(authorId, limit);
        for (PhotoCardVO vo : list) {
            vo.setCoverUrl(toUrl(vo.getCoverKey()));
        }
        return list;
    }

    @Override
    public List<MyPhotoVO> listMine(Long userId) {
        List<MyPhotoVO> list = photoMapper.selectMyPhotos(userId);
        for (MyPhotoVO vo : list) {
            vo.setCoverUrl(toUrl(vo.getCoverKey()));
        }
        return list;
    }
}
