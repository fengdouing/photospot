package com.photospot.service.impl;

import com.photospot.common.BizException;
import com.photospot.common.ErrorCode;
import com.photospot.entity.Asset;
import com.photospot.mapper.AssetMapper;
import com.photospot.service.UploadService;
import com.photospot.util.ExifUtil;
import com.photospot.vo.ExifVO;
import com.photospot.vo.UploadVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * 上传实现：
 * 1) 大小 / 文件头（magic number）校验；
 * 2) MD5 去重：已存在直接复用；
 * 3) 写入 app.upload-dir（默认 uploads/），object_key = files/up/{md5}.{ext}；
 * 4) 用 ImageIO 读宽高（webp 可能为 null）。
 */
@Service
public class UploadServiceImpl implements UploadService {

    private static final long MAX_SIZE = 30L * 1024 * 1024;

    private final AssetMapper assetMapper;
    private final String uploadDir;

    public UploadServiceImpl(AssetMapper assetMapper,
                             @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.assetMapper = assetMapper;
        this.uploadDir = uploadDir;
    }

    private static String detectMime(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return "image/jpeg";
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return "image/png";
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F' && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "image/webp";
        return null;
    }

    private static String hex(byte[] bytes, String algo) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance(algo).digest(bytes));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public UploadVO upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "请选择要上传的图片");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BizException(ErrorCode.UPLOAD_SIZE);
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (Exception e) {
            throw new BizException(ErrorCode.BAD_REQUEST, "读取文件失败");
        }
        String mime = detectMime(bytes);
        if (mime == null) {
            throw new BizException(ErrorCode.UPLOAD_FORMAT);
        }
        String md5 = hex(bytes, "MD5");
        ExifVO exif = ExifUtil.parse(bytes);
        Asset exist = assetMapper.findByMd5(md5);
        if (exist != null) {
            UploadVO vo = new UploadVO(exist.getId(), "/" + exist.getObjectKey(), exist.getWidth(), exist.getHeight(), md5);
            vo.setExif(exif);
            return vo;
        }
        String ext = mime.equals("image/png") ? "png" : mime.equals("image/webp") ? "webp" : "jpg";
        String filename = md5 + "." + ext;
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            Files.write(dir.resolve(filename), bytes);
        } catch (Exception e) {
            throw new BizException(ErrorCode.SYSTEM_ERROR, "图片保存失败");
        }
        Integer w = null;
        Integer h = null;
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img != null) {
                w = img.getWidth();
                h = img.getHeight();
            }
        } catch (Exception ignored) {
        }
        Asset a = new Asset();
        a.setMd5(md5);
        a.setSha256(hex(bytes, "SHA-256"));
        a.setStorage("LOCAL");
        a.setObjectKey("files/up/" + filename);
        a.setSize((long) bytes.length);
        a.setMime(mime);
        a.setWidth(w);
        a.setHeight(h);
        a.setRefCount(0);
        assetMapper.insert(a);
        UploadVO vo = new UploadVO(a.getId(), "/" + a.getObjectKey(), w, h, md5);
        vo.setExif(exif);
        return vo;
    }
}
