package com.photospot.util;

import com.drew.imaging.ImageMetadataReader;
import com.drew.lang.Rational;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import com.photospot.vo.ExifVO;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 从图片字节里读取 EXIF 曝光参数：光圈 / 快门 / ISO / 焦段 / 拍摄时间 / 机身。
 * 读不到（截图、截图另存、被压缩过）时返回 hasExif=false，由前端引导用户手填或标记为截图。
 */
public final class ExifUtil {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter EXIF_FMT = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss");

    private ExifUtil() {
    }

    /**
     * 兼容各种 EXIF 数值类型：RATIONAL / Double / Float / Integer / int[]{分子,分母} / long[]{分子,分母}。
     * 不同相机与图像软件写出的类型不一致，不能只认 Rational。
     */
    private static Double num(ExifSubIFDDirectory sub, int tag) {
        Object obj = null;
        try {
            obj = sub.getObject(tag);
        } catch (Exception ignored) {
        }
        if (obj == null) {
            return null;
        }
        if (obj instanceof Rational r) {
            return r.getDenominator() == 0 ? null : r.doubleValue();
        }
        if (obj instanceof Number n) {
            return n.doubleValue();
        }
        if (obj instanceof int[] arr && arr.length == 2) {
            return arr[1] == 0 ? null : (double) arr[0] / arr[1];
        }
        if (obj instanceof long[] arr && arr.length == 2) {
            return arr[1] == 0 ? null : (double) arr[0] / arr[1];
        }
        if (obj instanceof Number[] arr && arr.length == 2 && arr[1].doubleValue() != 0) {
            return arr[0].doubleValue() / arr[1].doubleValue();
        }
        return null;
    }

    public static ExifVO parse(byte[] bytes) {
        ExifVO vo = new ExifVO();
        vo.setHasExif(false);
        try {
            Metadata metadata = ImageMetadataReader.readMetadata(new ByteArrayInputStream(bytes));
            ExifSubIFDDirectory sub = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
            ExifIFD0Directory ifd0 = metadata.getFirstDirectoryOfType(ExifIFD0Directory.class);

            if (sub != null) {
                Double fn = num(sub, ExifSubIFDDirectory.TAG_FNUMBER);
                if (fn != null && fn > 0) {
                    vo.setAperture(BigDecimal.valueOf(fn).setScale(1, RoundingMode.HALF_UP));
                }
                Double sec = num(sub, ExifSubIFDDirectory.TAG_EXPOSURE_TIME);
                if (sec != null && sec > 0) {
                    if (sec < 1) {
                        vo.setShutter("1/" + Math.round(1.0 / sec));
                    } else {
                        vo.setShutter(BigDecimal.valueOf(sec).stripTrailingZeros().toPlainString() + "s");
                    }
                }
                Double isoD = num(sub, ExifSubIFDDirectory.TAG_ISO_EQUIVALENT);
                if (isoD != null && isoD > 0) {
                    vo.setIso(isoD.intValue());
                }
                Double fl = num(sub, ExifSubIFDDirectory.TAG_FOCAL_LENGTH);
                if (fl != null && fl > 0) {
                    vo.setFocalLen((int) Math.round(fl));
                }
                // EXIF 的 DateTimeOriginal 是"相机本地时间"，直接按字符串解析，不做时区换算
                String dt = null;
                try {
                    dt = sub.getString(ExifSubIFDDirectory.TAG_DATETIME_ORIGINAL);
                } catch (Exception ignored) {
                }
                if (dt != null && dt.length() >= 19) {
                    try {
                        LocalDateTime t = LocalDateTime.parse(dt.trim(), EXIF_FMT);
                        vo.setShotAt(t.format(FMT));
                    } catch (Exception ignored) {
                    }
                }
            }
            if (ifd0 != null) {
                String make = ifd0.getDescription(ExifIFD0Directory.TAG_MAKE);
                String model = ifd0.getDescription(ExifIFD0Directory.TAG_MODEL);
                String cam = ((make == null ? "" : make.trim()) + " " + (model == null ? "" : model.trim())).trim();
                if (!cam.isEmpty()) {
                    vo.setCamera(cam);
                }
            }
            boolean has = vo.getAperture() != null || vo.getShutter() != null
                    || vo.getIso() != null || vo.getFocalLen() != null;
            vo.setHasExif(has);
        } catch (Exception e) {
            vo.setHasExif(false);
        }
        return vo;
    }
}
