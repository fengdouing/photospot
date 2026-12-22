package com.photospot.vo;

import java.util.ArrayList;
import java.util.List;

/** 规划路线里的一站（一个机位） */
public class PlanStopVO {

    /** 第几站，从 1 开始 */
    private Integer order;
    /** 机位 id（一定来自 spot 表，经过事实校验） */
    private Long spotId;
    /** 机位名（以数据库为准） */
    private String spotName;
    /** 建议到达时间，如 15:00 */
    private String arriveAt;
    /** 建议停留分钟数 */
    private Integer stayMinutes;
    /** 最佳时段（数据库） */
    private String bestTime;
    /** 朝向（数据库） */
    private String orientation;
    /** 到达难度 1~5（数据库） */
    private Integer difficulty;
    /** 推荐理由 */
    private String reason;
    /** 拍摄参数建议 */
    private String paramsTip;
    /** 该机位的参考作品 */
    private List<PhotoRefVO> refPhotos = new ArrayList<>();

    public Integer getOrder() { return order; }
    public void setOrder(Integer order) { this.order = order; }

    public Long getSpotId() { return spotId; }
    public void setSpotId(Long spotId) { this.spotId = spotId; }

    public String getSpotName() { return spotName; }
    public void setSpotName(String spotName) { this.spotName = spotName; }

    public String getArriveAt() { return arriveAt; }
    public void setArriveAt(String arriveAt) { this.arriveAt = arriveAt; }

    public Integer getStayMinutes() { return stayMinutes; }
    public void setStayMinutes(Integer stayMinutes) { this.stayMinutes = stayMinutes; }

    public String getBestTime() { return bestTime; }
    public void setBestTime(String bestTime) { this.bestTime = bestTime; }

    public String getOrientation() { return orientation; }
    public void setOrientation(String orientation) { this.orientation = orientation; }

    public Integer getDifficulty() { return difficulty; }
    public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getParamsTip() { return paramsTip; }
    public void setParamsTip(String paramsTip) { this.paramsTip = paramsTip; }

    public List<PhotoRefVO> getRefPhotos() { return refPhotos; }
    public void setRefPhotos(List<PhotoRefVO> refPhotos) { this.refPhotos = refPhotos; }
}