package com.jdspider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdspider.pojo.Item;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class JdSpider {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) throws Exception {
        // 1. 确定首页url
        String indexUrl = "https://re.jd.com/search?keyword=手机&ad_od=3&traffic_source=1004&re_dcp=202m0QjIIg%3D%3D&bd_vid=rHmsnjf4rjfvnjm3rHn1rHTdn-tznWNxnNtknj0&cu=true&utm_source=baidu-search&utm_medium=cpc&utm_campaign=t_262767352_baidusearch&utm_term=304792146367_0_dac4d85212803bc25ce30add1c9eeadc";
        // 2. 发送请求获取数据
        String html;
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(indexUrl);
            httpGet.setHeader("User-Agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) "
                    + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36");

            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                int statusCode = response.getStatusLine().getStatusCode();
                System.out.println("statusCode = " + statusCode);
                if (statusCode != 200) {
                    return;
                }
                html = EntityUtils.toString(response.getEntity(), "utf-8");
            }
        }

        // 3. 解析商品数据
        List<Item> items = parseItems(html);
        System.out.println("共解析到商品: " + items.size());
        for (Item item : items) {
            System.out.println(item);
        }
    }

    /**
     * 京东把商品数据放到了页面内 &lt;script&gt; 的 var configs = {...} JSON 里，
     * 商品数组在 configs.moduleInfo[*].data 中。
     * <p>
     * 注意：模块 id 不可靠，比如 goods-pc-search 装的是推荐商品，
     * 真正的搜索结果反而在 goods-pc-filter-upgrade 里。
     * 所以这里按标题命中 keyword 的数量来挑模块，命中最多的就是搜索结果列表。
     */
    private static List<Item> parseItems(String html) throws Exception {
        Document document = Jsoup.parse(html);

        String configJson = null;
        for (Element script : document.select("script")) {
            String data = script.data();
            if (data.contains("var configs")) {
                configJson = data;
                break;
            }
        }
        if (configJson == null) {
            throw new IllegalStateException("页面中没有找到 var configs 数据脚本");
        }

        // 去掉 "var configs = " 前缀和结尾的分号，只保留 JSON
        configJson = configJson.substring(configJson.indexOf('{'), configJson.lastIndexOf('}') + 1);
        JsonNode root = MAPPER.readTree(configJson);

        JsonNode goodsData = pickSearchModuleData(root);

        List<Item> items = new ArrayList<>();
        if (goodsData == null || !goodsData.isArray()) {
            return items;
        }

        String now = LocalDateTime.now().format(TIME_FORMAT);
        for (JsonNode node : goodsData) {
            if (!node.hasNonNull("spuId")) {
                continue;
            }
            Item item = new Item();
            // 商品对象里的 id 就是 sku，spuId 是 spu
            item.setSku(node.path("id").asLong());
            item.setSpu(node.path("spuId").asLong());
            item.setTitle(node.path("title").asText());
            if (node.hasNonNull("price")) {
                item.setPrice(node.get("price").asDouble());
            }

            String imageUrl = node.path("imageUrl").asText(null);
            if (imageUrl != null) {
                item.setPic("https://img14.360buyimg.com/n1/" + imageUrl);
            }

            String landUrl = node.path("landUrl").asText(null);
            item.setUrl(landUrl != null ? landUrl : "https://item.jd.com/" + item.getSku() + ".html");

            item.setCreated(now);
            item.setUpdated(now);
            items.add(item);
        }
        return items;
    }

    /**
     * 从 moduleInfo 里挑出搜索结果商品数组：
     * 标题命中 keyword 最多的模块就是搜索结果，命中数相同时再比较商品总数。
     */
    private static JsonNode pickSearchModuleData(JsonNode root) {
        String keyword = root.path("keyword").asText("");
        JsonNode bestData = null;
        int bestScore = -1;

        for (JsonNode module : root.path("moduleInfo")) {
            JsonNode data = module.path("data");
            if (!data.isArray()) {
                continue;
            }

            int total = 0;
            int matched = 0;
            for (JsonNode node : data) {
                if (!node.hasNonNull("spuId")) {
                    continue;
                }
                total++;
                if (!keyword.isEmpty() && node.path("title").asText().contains(keyword)) {
                    matched++;
                }
            }
            if (total == 0) {
                continue;
            }

            // 命中 keyword 的权重远大于商品数量，避免推荐模块商品更多时被选中
            int score = matched * 100 + total;
            if (score > bestScore) {
                bestScore = score;
                bestData = data;
            }
        }
        return bestData;
    }
}
