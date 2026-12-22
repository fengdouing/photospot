package com.photospot.ai.agent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.photospot.ai.AgentTool;
import com.photospot.mapper.PhotoMapper;
import com.photospot.vo.PhotoCardVO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 工具 rank_photos：给某个机位挑出最受欢迎的作品当参考图（按点赞数倒序）。
 */
@Component
public class RankPhotosTool implements AgentTool {

    private final PhotoMapper photoMapper;
    private final ObjectMapper objectMapper;

    public RankPhotosTool(PhotoMapper photoMapper, ObjectMapper objectMapper) {
        this.photoMapper = photoMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public String name() {
        return "rank_photos";
    }

    @Override
    public String description() {
        return "按点赞数倒序返回某个机位下最受欢迎的作品（photoId、标题、封面地址、点赞数），用作规划里的参考作品";
    }

    @Override
    public String paramsSchema() {
        return """
                {
                  "type": "object",
                  "properties": {
                    "spotId": {"type": "integer", "description": "机位 id"},
                    "limit": {"type": "integer", "minimum": 1, "maximum": 10, "description": "返回几条，默认 3"}
                  },
                  "required": ["spotId"]
                }
                """;
    }

    @Override
    public String execute(String argsJson) throws Exception {
        JsonNode args = objectMapper.readTree(argsJson == null || argsJson.isBlank() ? "{}" : argsJson);
        long spotId = args.path("spotId").asLong(0);
        int limit = args.path("limit").asInt(3);
        if (limit <= 0) {
            limit = 3;
        }
        if (limit > 10) {
            limit = 10;
        }
        ArrayNode arr = objectMapper.createArrayNode();
        if (spotId <= 0) {
            return arr.toString();
        }
        List<PhotoCardVO> list = new ArrayList<>(photoMapper.selectBySpot(spotId, 30));
        list.sort(Comparator.comparingInt((PhotoCardVO c) -> c.getLikeCount() == null ? 0 : c.getLikeCount()).reversed());
        int n = 0;
        for (PhotoCardVO c : list) {
            if (n++ >= limit) {
                break;
            }
            ObjectNode node = arr.addObject();
            node.put("photoId", c.getId());
            node.put("title", c.getTitle());
            node.put("coverUrl", toUrl(c.getCoverKey()));
            node.put("likeCount", c.getLikeCount());
        }
        return arr.toString();
    }

    /** 数据库里存的是 files/xxx.jpg，对外要变成 /files/xxx.jpg */
    private static String toUrl(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        if (key.startsWith("http") || key.startsWith("/")) {
            return key;
        }
        return "/" + key;
    }
}