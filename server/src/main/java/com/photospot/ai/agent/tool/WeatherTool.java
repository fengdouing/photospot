package com.photospot.ai.agent.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.photospot.ai.AgentTool;
import com.photospot.ai.AiProperties;
import com.photospot.vo.WeatherVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 工具 get_weather：查某城市某天的天气 + 日落时间（和风天气）。
 * 没有配置 weather-key 或接口不可用时，统一返回 {"available":false,"note":"天气暂不可用"}，
 * 绝不让规划因为天气挂掉。
 */
@Component
public class WeatherTool implements AgentTool {

    private static final Logger log = LoggerFactory.getLogger(WeatherTool.class);

    private final AiProperties props;
    private final ObjectMapper objectMapper;

    public WeatherTool(AiProperties props, ObjectMapper objectMapper) {
        this.props = props;
        this.objectMapper = objectMapper;
    }

    @Override
    public String name() {
        return "get_weather";
    }

    @Override
    public String description() {
        return "查询某个城市某一天的天气（天气文字、最低/最高温、日落时间、拍摄建议）；不可用时返回 available=false";
    }

    @Override
    public String paramsSchema() {
        return """
                {
                  "type": "object",
                  "properties": {
                    "city": {"type": "string", "description": "城市名，如 上海"},
                    "date": {"type": "string", "description": "日期 yyyy-MM-dd，不知道就填今天"}
                  },
                  "required": ["city", "date"]
                }
                """;
    }

    @Override
    public String execute(String argsJson) throws Exception {
        JsonNode args = objectMapper.readTree(argsJson == null || argsJson.isBlank() ? "{}" : argsJson);
        String city = args.path("city").asText("");
        String date = args.path("date").asText("");
        WeatherVO vo = query(city, date);
        return objectMapper.writeValueAsString(vo);
    }

    /** 供工具调用与规则模式共用的查询方法，永远不抛异常 */
    public WeatherVO query(String city, String date) {
        WeatherVO vo = new WeatherVO();
        String key = props.getWeatherKey();
        if (key == null || key.isBlank() || city == null || city.isBlank()) {
            vo.setAvailable(false);
            vo.setNote("天气暂不可用");
            return vo;
        }
        try {
            // 第一步：城市名 → LocationID（和风天气的天气接口只认 LocationID）
            String geoUrl = "https://geoapi.qweather.com/v3/location/search?location=" + enc(city)
                    + "&key=" + enc(key) + "&number=1";
            JsonNode geo = objectMapper.readTree(get(geoUrl));
            String locationId = geo.path("location").path(0).path("id").asText("");
            if (locationId.isEmpty()) {
                throw new IllegalStateException("城市未匹配到 LocationID");
            }

            // 第二步：取 3 天预报，按日期挑一天
            String url = "https://devapi.qweather.com/v7/weather/3d?location=" + locationId + "&key=" + enc(key);
            JsonNode root = objectMapper.readTree(get(url));
            JsonNode daily = pickDaily(root.path("daily"), date);
            if (daily == null || daily.isMissingNode() || daily.isNull()) {
                throw new IllegalStateException("没有拿到天气预报");
            }

            vo.setAvailable(true);
            vo.setText(daily.path("textDay").asText(""));
            vo.setTempMin(intOrNull(daily.path("tempMin")));
            vo.setTempMax(intOrNull(daily.path("tempMax")));
            vo.setSunset(daily.path("sunset").asText(""));
            vo.setSuggestion(suggest(vo));
            return vo;
        } catch (Exception e) {
            log.warn("天气查询失败（已降级为不可用）：{}", e.getMessage());
            vo.setAvailable(false);
            vo.setNote("天气暂不可用");
            return vo;
        }
    }

    private JsonNode pickDaily(JsonNode daily, String date) {
        if (daily == null || !daily.isArray() || daily.isEmpty()) {
            return null;
        }
        for (JsonNode d : daily) {
            if (date != null && date.equals(d.path("fxDate").asText(""))) {
                return d;
            }
        }
        return daily.get(0);
    }

    /** 根据天气给一句拍摄建议 */
    private static String suggest(WeatherVO vo) {
        String text = vo.getText() == null ? "" : vo.getText();
        if (text.contains("雨")) {
            return "有雨，带雨具并给镜头做防雨";
        }
        if (text.contains("雪")) {
            return "有雪，路滑注意安全，相机电池保温";
        }
        if (vo.getTempMin() != null && vo.getTempMin() <= 5) {
            return "气温偏低，注意保暖，多带一块电池";
        }
        if (text.contains("晴")) {
            return "天气不错，注意顺光/逆光方向，带遮光罩";
        }
        return "天气一般，注意云层变化，带三脚架更稳";
    }

    private String get(String url) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(Math.max(1000, props.getToolTimeoutMs() - 1000));
        return RestClient.builder().requestFactory(factory).build()
                .get().uri(url).retrieve().body(String.class);
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static Integer intOrNull(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        String t = node.asText("").trim();
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}