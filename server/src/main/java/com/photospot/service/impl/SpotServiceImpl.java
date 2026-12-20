package com.photospot.service.impl;

import com.photospot.common.BizException;
import com.photospot.common.ErrorCode;
import com.photospot.dto.SpotCreateReq;
import com.photospot.entity.Asset;
import com.photospot.entity.Spot;
import com.photospot.mapper.AssetMapper;
import com.photospot.mapper.PhotoMapper;
import com.photospot.mapper.SpotMapper;
import com.photospot.service.SpotService;
import com.photospot.util.GeoUtil;
import com.photospot.vo.PhotoCardVO;
import com.photospot.vo.SpotCardVO;
import com.photospot.vo.SpotDetailVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** 机位服务实现：坐标按隐私档脱敏后返回 */
@Service
public class SpotServiceImpl implements SpotService {

    private final SpotMapper spotMapper;
    private final PhotoMapper photoMapper;
    private final AssetMapper assetMapper;

    public SpotServiceImpl(SpotMapper spotMapper, PhotoMapper photoMapper, AssetMapper assetMapper) {
        this.spotMapper = spotMapper;
        this.photoMapper = photoMapper;
        this.assetMapper = assetMapper;
    }

    private static String toUrl(String key) {
        if (key == null || key.isBlank()) return null;
        if (key.startsWith("http") || key.startsWith("/")) return key;
        return "/" + key;
    }

    /** 0 精确；1 模糊到 ~500m 网格；2 隐藏（不返回坐标） */
    private static void applyPrivacy(SpotCardVO vo) {
        int p = vo.getPrivacy() == null ? 0 : vo.getPrivacy();
        if (p == 1) {
            if (vo.getLat() != null) vo.setLat(BigDecimal.valueOf(GeoUtil.mask(vo.getLat().doubleValue())));
            if (vo.getLng() != null) vo.setLng(BigDecimal.valueOf(GeoUtil.mask(vo.getLng().doubleValue())));
        } else if (p == 2) {
            vo.setLat(null);
            vo.setLng(null);
        }
    }

    @Override
    public List<SpotCardVO> list(String city, String theme, int limit) {
        String c = city == null || city.isBlank() ? null : city.trim();
        String t = theme == null || theme.isBlank() ? null : theme.trim();
        List<SpotCardVO> list = spotMapper.selectCards(c, t, limit);
        for (SpotCardVO vo : list) {
            vo.setCoverUrl(toUrl(vo.getCoverKey()));
            applyPrivacy(vo);
        }
        return list;
    }

    @Override
    public SpotDetailVO detail(Long id) {
        Spot s = spotMapper.selectById(id);
        if (s == null || s.getDeletedAt() != null) {
            throw new BizException(ErrorCode.SPOT_NOT_FOUND);
        }
        SpotDetailVO vo = new SpotDetailVO();
        vo.setId(s.getId());
        vo.setCreatorId(s.getCreatorId());
        vo.setName(s.getName());
        vo.setCity(s.getCity());
        vo.setProvince(s.getProvince());
        vo.setTheme(s.getTheme());
        vo.setPrivacy(s.getPrivacy());
        vo.setPhotoCount(s.getPhotoCount());
        vo.setBestTime(s.getBestTime());
        vo.setBestSeason(s.getBestSeason());
        vo.setOrientation(s.getOrientation());
        vo.setDifficulty(s.getDifficulty());
        vo.setAccess(s.getAccess());
        vo.setTips(s.getTips());
        vo.setLat(s.getLat());
        vo.setLng(s.getLng());
        if (s.getCoverAssetId() != null) {
            Asset cover = assetMapper.selectById(s.getCoverAssetId());
            if (cover != null) {
                vo.setCoverUrl(toUrl(cover.getObjectKey()));
            }
        }
        applyPrivacy(vo);

        List<PhotoCardVO> photos = new ArrayList<>(photoMapper.selectBySpot(id, 24));
        for (PhotoCardVO p : photos) {
            p.setCoverUrl(toUrl(p.getCoverKey()));
        }
        vo.setPhotos(photos);
        return vo;
    }

    @Override
    public void delete(Long userId, Long spotId) {
        Spot s = spotMapper.selectById(spotId);
        if (s == null || s.getDeletedAt() != null) {
            throw new BizException(ErrorCode.SPOT_NOT_FOUND);
        }
        if (!s.getCreatorId().equals(userId)) {
            throw new BizException(ErrorCode.SPOT_FORBIDDEN);
        }
        spotMapper.softDelete(spotId, userId);
    }

    @Override
    public Long create(Long userId, SpotCreateReq req) {
        double lat = req.lat();
        double lng = req.lng();
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new BizException(ErrorCode.BAD_REQUEST, "经纬度超出范围");
        }
        Spot s = new Spot();
        s.setName(req.name().trim());
        s.setCreatorId(userId);
        s.setProvince(req.province());
        s.setCity(req.city().trim());
        s.setLat(BigDecimal.valueOf(lat));
        s.setLng(BigDecimal.valueOf(lng));
        s.setGeohash(GeoUtil.encode(lat, lng, 12));
        int privacy = req.privacy() == null ? 1 : Math.max(0, Math.min(2, req.privacy()));
        s.setPrivacy(privacy);
        s.setTheme(req.theme());
        s.setBestTime(req.bestTime());
        s.setBestSeason(req.bestSeason());
        s.setOrientation(req.orientation());
        s.setDifficulty(req.difficulty() == null ? 1 : Math.max(1, Math.min(5, req.difficulty())));
        s.setAccess(req.access());
        s.setTips(req.tips());
        s.setCoverAssetId(req.coverAssetId());
        s.setPhotoCount(0);
        s.setFavCount(0);
        s.setStatus(1);
        spotMapper.insert(s);
        return s.getId();
    }
}
