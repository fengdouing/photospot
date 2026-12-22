package com.photospot.vo;

import com.fasterxml.jackson.annotation.JsonInclude;

/** 天气信息：拿不到时 available=false，其余字段不输出 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeatherVO {

    /** 是否拿到了真实天气 */
    private boolean available;
    /** 天气文字，如「多云转晴」 */
    private String text;
    /** 最低温（℃） */
    private Integer tempMin;
    /** 最高温（℃） */
    private Integer tempMax;
    /** 日落时间，如 17:42 */
    private String sunset;
    /** 给拍摄者的建议 */
    private String suggestion;
    /** 不可用时的说明 */
    private String note;

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Integer getTempMin() { return tempMin; }
    public void setTempMin(Integer tempMin) { this.tempMin = tempMin; }

    public Integer getTempMax() { return tempMax; }
    public void setTempMax(Integer tempMax) { this.tempMax = tempMax; }

    public String getSunset() { return sunset; }
    public void setSunset(String sunset) { this.sunset = sunset; }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}