package com.photospot.vo;

/** SSE 里推给前端的一条「步骤」：正在检索机位… / 找到 12 个机位 */
public class AgentStepVO {

    /** 第几轮（一次 LLM 往返算一步） */
    private int step;
    /** 工具名，如 search_spots；非工具步骤用 intent / plan / cache / fallback */
    private String tool;
    /** running / ok / fail */
    private String status;
    /** 给用户看的一句话 */
    private String text;

    public AgentStepVO() {
    }

    public AgentStepVO(int step, String tool, String status, String text) {
        this.step = step;
        this.tool = tool;
        this.status = status;
        this.text = text;
    }

    public int getStep() { return step; }
    public void setStep(int step) { this.step = step; }

    public String getTool() { return tool; }
    public void setTool(String tool) { this.tool = tool; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}