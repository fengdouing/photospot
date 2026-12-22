package com.photospot.ai.agent.tool;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.photospot.ai.AgentTool;
import com.photospot.entity.Spot;
import com.photospot.mapper.SpotMapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 工具 search_spots：按城市 / 题材 / 最大难度检索机位。
 * 只查 status=1 且未删除的机位，返回精简摘要（控制上下文长度）。
 */
@Component
public class SpotSearchTool implements AgentTool {

    private final SpotMapper spotMapper;
    private final ObjectMapper objectMapper;

    public SpotSearchTool(SpotMapper spotMapper, ObjectMapper objectMapper) {
        this.spotMapper = spotMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public String name() {
        return "search_spots";
    }

    @Override
    public String description() {
        return "按城市（必填）、题材、最大难度检索机位，返回机位摘要列表（spotId、名称、题材、难度、最佳时段、朝向、收藏数）";
    }

    @Override
    public String paramsSchema() {
        return """
                {
                  "type": "object",
                  "properties": {
                    "city": {"type": "string", "description": "城市名，如 上海"},
                    "theme": {"type": "string", "description": "题材，如 风光 / 建筑 / 街拍 / 夜景 / 人像"},
                    "maxDifficulty": {"type": "integer", "minimum": 1, "maximum": 5, "description": "到达难度上限 1~5，不填表示不限"},
                    "limit": {"type": "integer", "minimum": 1, "maximum": 20, "description": "最多返回几条，默认 10"}
                  },
                  "required": ["city"]
                }
                """;
    }

    @Override
    public String execute(String argsJson) throws Exception {
        JsonNode args = objectMapper.readTree(argsJson == null || argsJson.isBlank() ? "{}" : argsJson);
        String city = text(args, "city");
        String theme = text(args, "theme");
        int maxDifficulty = args.path("maxDifficulty").asInt(0);
        int limit = args.path("limit").asInt(10);
        if (limit <= 0) {
            limit = 10;
        }
        if (limit > 20) {
            limit = 20;
        }

        LambdaQueryWrapper<Spot> w = new LambdaQueryWrapper<>();
        w.eq(Spot::getStatus, 1).isNull(Spot::getDeletedAt);
        if (city != null) {
            w.eq(Spot::getCity, city);
        }
        if (theme != null) {
            w.eq(Spot::getTheme, theme);
        }
        if (maxDifficulty >= 1 && maxDifficulty <= 5) {
            w.le(Spot::getDifficulty, maxDifficulty);
        }
        w.orderByDesc(Spot::getFavCount).orderByDesc(Spot::getPhotoCount).orderByDesc(Spot::getId);
        w.last("LIMIT " + limit);

        List<Spot> spots = spotMapper.selectList(w);
        ArrayNode arr = objectMapper.createArrayNode();
        for (Spot s : spots) {
            ObjectNode n = arr.addObject();
            n.put("spotId", s.getId());
            n.put("name", s.getName());
            n.put("theme", s.getTheme());
            n.put("difficulty", s.getDifficulty());
            n.put("bestTime", s.getBestTime());
            n.put("orientation", s.getOrientation());
            n.put("favCount", s.getFavCount());
        }
        return arr.toString();
    }

    private static String text(JsonNode args, String field) {
        JsonNode n = args.path(field);
        if (n.isMissingNode() || n.isNull()) {
            return null;
        }
        String v = n.asText("").trim();
        return v.isEmpty() ? null : v;
    }
}