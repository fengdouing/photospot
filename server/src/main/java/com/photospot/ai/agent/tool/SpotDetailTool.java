package com.photospot.ai.agent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.photospot.ai.AgentTool;
import com.photospot.entity.Spot;
import com.photospot.mapper.SpotMapper;
import org.springframework.stereotype.Component;

/**
 * 工具 get_spot_detail：查单个机位的完整资料（朝向、最佳时段/季节、到达方式、注意事项…）。
 */
@Component
public class SpotDetailTool implements AgentTool {

    private final SpotMapper spotMapper;
    private final ObjectMapper objectMapper;

    public SpotDetailTool(SpotMapper spotMapper, ObjectMapper objectMapper) {
        this.spotMapper = spotMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public String name() {
        return "get_spot_detail";
    }

    @Override
    public String description() {
        return "按 spotId 查某个机位的详细资料：城市、经纬度、朝向、最佳时段、最佳季节、难度、到达方式、注意事项、作品数、收藏数";
    }

    @Override
    public String paramsSchema() {
        return """
                {
                  "type": "object",
                  "properties": {
                    "spotId": {"type": "integer", "description": "机位 id，必须来自 search_spots 的返回"}
                  },
                  "required": ["spotId"]
                }
                """;
    }

    @Override
    public String execute(String argsJson) throws Exception {
        JsonNode args = objectMapper.readTree(argsJson == null || argsJson.isBlank() ? "{}" : argsJson);
        long spotId = args.path("spotId").asLong(0);
        ObjectNode node = objectMapper.createObjectNode();
        node.put("spotId", spotId);

        Spot s = spotId <= 0 ? null : spotMapper.selectById(spotId);
        if (s == null || s.getStatus() == null || s.getStatus() != 1 || s.getDeletedAt() != null) {
            node.put("error", "机位不存在或已下架");
            return node.toString();
        }
        node.put("name", s.getName());
        node.put("city", s.getCity());
        node.put("lat", s.getLat());
        node.put("lng", s.getLng());
        node.put("orientation", s.getOrientation());
        node.put("bestTime", s.getBestTime());
        node.put("bestSeason", s.getBestSeason());
        node.put("difficulty", s.getDifficulty());
        node.put("access", s.getAccess());
        node.put("tips", s.getTips());
        node.put("photoCount", s.getPhotoCount());
        node.put("favCount", s.getFavCount());
        return node.toString();
    }
}