package com.github.catvod.spider;


import android.text.TextUtils;
import android.util.Base64;

import com.github.catvod.bean.Class;
import com.github.catvod.bean.Filter;
import com.github.catvod.bean.Result;
import com.github.catvod.bean.Vod;
import com.github.catvod.crawler.Spider;
import com.github.catvod.net.OkHttp;
import com.github.catvod.utils.Util;


import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
// java.util.stream.Collectors 需要API 24+, 已移除, 改用手动拼接
// import java.util.stream.Collectors;
import java.util.regex.Pattern;
// [BUG修复] java.util.Base64 需要API 26+, 改用 android.util.Base64 (兼容所有API级别)
// import java.util.Base64;

import javax.crypto.spec.SecretKeySpec;
import javax.crypto.Mac;

import java.nio.charset.StandardCharsets;


public class Btt extends Spider {


    // 地址发布页：https://www.bttwo.vip/
    // private static final String siteUrl = "https://www.bttwo.org/";
    private static final String siteUrl = "https://www.bttwo.life";

    private static final String SECRET_KEY = "nbmovie2024secretkey";


    private HashMap<String, String> getHeaders() {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("User-Agent", Util.CHROME);
        return headers;
    }

    private Filter getFilter(String name, String key, Elements texts) {
        List<Filter.Value> values = new ArrayList<>();
        for (Element text : texts) {
            values.add(new Filter.Value(text.text(), text.attr("href").replace("?", "")));
        }
        return new Filter(key, name, values);
    }


    public String homeContent(boolean filter) {
        List<Vod> list = new ArrayList<>();
        List<Class> classes = new ArrayList<>();
        LinkedHashMap<String, List<Filter>> filters = new LinkedHashMap<>();
        Document doc = Jsoup.parse(OkHttp.string(siteUrl, getHeaders()));
        Elements filterdoc = Jsoup.parse(OkHttp.string(siteUrl + "/filter", getHeaders())).select("div.flex.flex-wrap.gap-2");
        // Map<String, String> idName = new HashMap<>();
        for (Element element1 : filterdoc.get(0).select("a")) {
            if (element1.text().equals("全部分类"))  continue;
            classes.add(new Class(element1.attr("href"), element1.text()));
        }
        if (filter) {
            List<Filter> array = new ArrayList<>();
            for (Element element2 : filterdoc) {
                if (element2.selectFirst("a").text().equals("全部分类"))  continue;
                array.add(getFilter(element2.selectFirst("a").text(), element2.select("a:nth-child(2)").attr("href").replaceAll("[^a-zA-Z]", ""), element2.select("a")));
            }
            for (Class item : classes) {
                String typeId = item.getTypeId();
                filters.put(typeId, array);
            }
        }
        // idName.put("new-movie", "最新电影");
        // idName.put("hot", "热门下载");
        // idName.put("hot-month", "本月热门");
        // idName.put("zgjun", "国产剧");
        // idName.put("meiju", "美剧");
        // idName.put("jpsrtv", "日韩剧");
        // for (Map.Entry<String, String> entry : idName.entrySet()) {
        //     String id = entry.getKey();
        //     String name = entry.getValue();
        //     classes.add(new Class(id, name));
        // }
        for (Element element : doc.selectFirst("div.mb-16").select("div:nth-child(2) div.block a")) {
            String img = element.select("img:nth-child(1)").attr("data-src");
            String name = element.select("h3").text();
            String remark = element.select("span.absolute").text();
            String id = element.attr("href");
            list.add(new Vod(id, name, img, remark));
        }
        return Result.string(classes, list, filters);

    }


    public String categoryContent(String tid, String pg, boolean filter, HashMap<String, String> extend) {
        List<Vod> list = new ArrayList<>();
        String target = siteUrl + String.format("/filter%s", tid);
        if (!"1".equals(pg)) {
            target = siteUrl + String.format("/filter%s&page%s", tid, pg);
        }
        if (extend != null) {
            for (String val : extend.values()) {
                String trim = val.trim();
                if (trim.length() != 0) {
                    target = target + "&" + trim;
                }
            }
        }
        Document doc = Jsoup.parse(OkHttp.string(target, getHeaders()));
        for (Element element : doc.select(".flex-grow div.grid div.block a")) {
            String img = element.select("img:nth-child(1)").attr("data-src");
            String name = element.select("h3").text();
            String remark = element.select("span.absolute").text();
            String id = element.attr("href");
            list.add(new Vod(id, name, img, remark));
        }
        return Result.string(list);
    }


    public String detailContent(List<String> ids) {
        // Document doc = Jsoup.parse(OkHttp.string(siteUrl.concat("movie/").concat(ids.get(0)).concat(".html"), getHeaders()));
        // String name = doc.select(".moviedteail_tt > h1:nth-child(1)").text();
        // String remarks = doc.select(".moviedteail_list > li:nth-child(3) > a:nth-child(1)").text();
        // String img = doc.select(".dyimg > img:nth-child(1)").attr("src");
        // String type = doc.select(".moviedteail_list > li:nth-child(1) a").text();
        // String actor = doc.select(".moviedteail_list > li:nth-child(8) > a").text();
        // String content = doc.select(".yp_context > p:nth-child(1)").text();
        // String director = doc.select(".moviedteail_list > li:nth-child(6) a").text();
        // String area = doc.select(".moviedteail_list > li:nth-child(2) a").text();

        // Vod vod = new Vod();
        // vod.setVodId(ids.get(0));
        // vod.setVodPic(img);
        // vod.setVodName(name);
        // vod.setVodActor(actor);
        // vod.setVodRemarks(remarks);
        // vod.setVodYear(remarks);
        // vod.setVodArea(area);
        // vod.setVodContent(content);
        // vod.setVodDirector(director);
        // vod.setTypeName(type);


        // Map<String, String> sites = new LinkedHashMap<>();
        // Elements sources = doc.select(".mi_paly_box > div:nth-child(1) > div:nth-child(1) > span");
        // Elements sourceList = doc.select(".paly_list_btn");
        // for (int i = 0; i < sources.size(); i++) {
        //     Element source = sources.get(i);
        //     String sourceName = source.text();
        //     Elements playList = sourceList.get(i).select("a");
        //     List<String> vodItems = new ArrayList<>();
        //     for (int j = 0; j < playList.size(); j++) {
        //         Element e = playList.get(j);
        //         vodItems.add(e.text() + "$" + e.attr("href"));
        //     }
        //     if (vodItems.size() > 0) {
        //         sites.put(sourceName, TextUtils.join("#", vodItems));
        //     }
        // }
        // if (sites.size() > 0) {
        //     vod.setVodPlayFrom(TextUtils.join("$$$", sites.keySet()));
        //     vod.setVodPlayUrl(TextUtils.join("$$$", sites.values()));
        // }


        // return Result.string(vod);
        try {
            // 播放页同时也是详情页
            String playPageUrl = siteUrl + ids.get(0);
            Document doc = Jsoup.parse(OkHttp.string(playPageUrl));

            // === 基本信息 ===
            // 标题：h1.text-lg.font-bold.text-white
            String name = doc.select(".movie-poster h1.text-lg").text().trim();
            if (name.isEmpty()) {
                name = doc.select("h1.text-xl.font-bold, h1.text-lg.font-bold").text().trim();
            }

            // 海报：.movie-poster img
            String img = doc.select(".movie-poster img").attr("src");
            if (img.isEmpty()) {
                img = doc.selectFirst("meta[property=og:image]") != null
                        ? doc.selectFirst("meta[property=og:image]").attr("content") : "";
            }

            // 简介：og:description
            String content = "";
            Element ogDesc = doc.selectFirst("meta[property=og:description]");
            if (ogDesc != null) {
                content = ogDesc.attr("content");
            }

            // === 从 grid-cols-3 提取详细信息 ===
            Map<String, String> detailMap = parseDetailGrid(doc);

            String type = detailMap.getOrDefault("类型", "");
            String director = detailMap.getOrDefault("导演", "");
            String actor = detailMap.getOrDefault("主演", "");
            String area = detailMap.getOrDefault("地区", "");
            String releaseDate = detailMap.getOrDefault("上映", "");

            // 年份：从上映日期或页面提取
            String year = "";
            if (!releaseDate.isEmpty()) {
                Matcher ym = Pattern.compile("(\\d{4})").matcher(releaseDate);
                if (ym.find()) year = ym.group(1);
            }
            if (year.isEmpty()) {
                // 从 .movie-poster 区域提取年份
                Elements spans = doc.select(".movie-poster .text-gray-400");
                for (Element span : spans) {
                    String t = span.text().trim();
                    if (t.matches("\\d{4}")) { year = t; break; }
                }
            }

            // 备注：总集数
            String remarks = "";
            Elements metaSpans = doc.select(".movie-poster .text-gray-400");
            for (Element span : metaSpans) {
                String t = span.text().trim();
                if (t.contains("集")) { remarks = t; break; }
            }

            // === 构建 Vod 对象 ===
            Vod vod = new Vod();
            vod.setVodId(ids.get(0));
            vod.setVodName(name);
            vod.setVodPic(img);
            vod.setVodActor(actor);
            vod.setVodRemarks(remarks);
            vod.setVodYear(year);
            vod.setVodArea(area);
            vod.setVodContent(content);
            vod.setVodDirector(director);
            vod.setTypeName(type);

            // === 播放列表 ===
            // 新页面使用 a.episode-link 元素，每个都有：
            //   href="/play/ch45apamw"  → 播放页路径
            //   dataid="33843"          → 后端播放 ID
            //   data-line="1"           → 播放线路
            //   data-episode="1"        → 集数
            Map<String, List<String>> playSources = new LinkedHashMap<>();

            // 提取所有剧集链接
            Elements episodeLinks = doc.select("a.episode-link[href*=/play/]");
            for (Element link : episodeLinks) {
                String href = link.attr("href");           // /play/ch45apamw
                String line = link.attr("data-line");      // 1
                String epText = link.text().trim();        // 集数文本

                if (href.isEmpty()) continue;

                // playSources.computeIfAbsent("线路" + line, k -> new ArrayList<>())
                //         .add(epText + "$" + href);
                // [BUG修复] computeIfAbsent需要API 24+, 改用兼容写法
                String lineKey = "线路" + line;
                if (!playSources.containsKey(lineKey)) playSources.put(lineKey, new ArrayList<>());
                playSources.get(lineKey).add(epText + "$" + href);
            }

            if (!playSources.isEmpty()) {
                // [BUG修复] String.join需要API 26+, Stream API需要API 24+, 改用TextUtils.join兼容所有版本
                vod.setVodPlayFrom(TextUtils.join("$$$", playSources.keySet()));
                List<String> urlList = new ArrayList<>();
                for (List<String> urls : playSources.values()) urlList.add(TextUtils.join("#", urls));
                vod.setVodPlayUrl(TextUtils.join("$$$", urlList));
                // vod.setVodPlayFrom(String.join("$$$", playSources.keySet()));
                // vod.setVodPlayUrl(playSources.values().stream()
                //         .map(list -> String.join("#", list))
                //         .collect(Collectors.joining("$$$")));
            }

            return Result.string(vod);

        } catch (Exception e) {
            return Result.get().msg("解析详情页失败: " + e.getMessage()).string();
        }
    }

    /**
     * 解析 grid-cols-3 中的详细信息
     * 结构：标签(.col-span-1.text-gray-500) + 值(.col-span-2.text-gray-300) 交替排列
     */
    private Map<String, String> parseDetailGrid(Document doc) {
        Map<String, String> map = new LinkedHashMap<>();
        Element grid = doc.selectFirst(".grid.grid-cols-3");
        if (grid == null) return map;

        Elements cols = grid.select(".col-span-1, .col-span-2");
        for (int i = 0; i < cols.size() - 1; i += 2) {
            String label = cols.get(i).text().trim();
            String value = cols.get(i + 1).text().trim();
            if (!label.isEmpty()) {
                map.put(label, value);
            }
        }
        return map;
    }


    public String searchContent(String key, boolean quick) {
        List<Vod> list = new ArrayList<>();
        // String target = siteUrl.concat("xsssearch?q=").concat(key);
        // String target = siteUrl.concat("xssssearch?q=").concat(key);
        String target = siteUrl.concat("/search?q=").concat(key);
        Document doc = Jsoup.parse(OkHttp.string(target, getHeaders()));
        for (Element element : doc.select(".flex-grow .group.relative > a")) {
            String img = element.select("img:nth-child(1)").attr("data-src");
            String name = element.select(".mt-2").text();
            String remark = element.select("div.top-2").text();
            String id = element.attr("href");
            list.add(new Vod(id, name, img, remark));
        }
        return Result.string(list);
    }

    public String playerContent(String flag, String id, List<String> vipFlags) {
        // return Result.get().url(id).parse().header(getHeaders()).string();
        try {
            // id 格式: /play/ch45apamw
            String playPath = id.startsWith("/") ? id : "/" + id;

            // Step 1: 请求播放页，提取 dataid 和 secretKey
            String playPageUrl = siteUrl + playPath;
            Document doc = Jsoup.parse(OkHttp.string(playPageUrl));
            String html = doc.html();

            // secretKey = URL 中 /play/ 后面的部分
            String secretKey = playPath.replaceAll(".*/play/", "");

            // dataid = 当前播放集的 dataid 属性
            // 从 episode-link 中匹配当前播放路径
            String dataid = "";
            Elements epLinks = doc.select("a.episode-link[href*=/play/]");
            for (Element link : epLinks) {
                if (link.attr("href").equals(playPath)) {
                    dataid = link.attr("dataid");
                    break;
                }
            }

            // 如果没找到，尝试从页面 JS 中提取
            if (dataid.isEmpty()) {
                // Matcher dm = Pattern.compile("var\\s+vodid\\s*=\\s*'([^']+)'").matcher(html);
                // if (dm.find()) {
                //     // vodid 是电影 ID，不是 dataid
                //     // 需要从 episodeManager 的 x-data 中提取
                // }
                // 从 x-data 提取第一个 dataid
                Matcher xdm = Pattern.compile("handleEpisodeClick[^']*'[^']*'\\s*,\\s*'(\\d+)'").matcher(html);
                if (xdm.find()) {
                    dataid = xdm.group(1);
                }
            }

            if (dataid.isEmpty()) {
                return Result.get().msg("无法提取 dataid").string();
            }

            // playKey = userlink（从 nav 的 x-data 中提取）
            String playKey = "0";
            Matcher ulm = Pattern.compile("userlink:\s*'([^']*)'").matcher(html);
            if (ulm.find() && !ulm.group(1).isEmpty()) {
                playKey = ulm.group(1);
            }

            // Step 2: 生成签名
            long timestamp = System.currentTimeMillis();
            String sign = generateSignature(dataid, secretKey, timestamp);
            
            // Step 3: 生成 k 参数 (XOR + Base64)
            String k = generateK(playKey);

            // Step 4: 请求播放地址
            // URL: /video/play?p={dataid}&v={secretKey}&q=1080&sign={sign}&t={timestamp}
            String apiUrl = String.format("%s/video/play?p=%s&v=%s&q=1080&s=%s&t=%d&k=%s",
                    siteUrl, dataid, secretKey, sign, timestamp, k);

            String jsonResponse = OkHttp.string(apiUrl);

            // Step 4: 解析响应
            // {"code":200,"data":{"play_id":33843,"quality_urls":[...]}}
            String m3u8Url = extractM3u8Url(jsonResponse);

            if (m3u8Url.isEmpty()) {
                return Result.get().msg("无法获取播放地址").string();
            }

            return Result.get()
                    .url(m3u8Url)
                    .parse()
                    .header(getHeaders())
                    .string();

        } catch (Exception e) {
            return Result.get().msg("获取播放地址失败: " + e.getMessage()).string();
        }
    }

    /**
     * HMAC-SHA256 签名生成
     *
     * @param dataid     播放 ID（如 "33843"）
     * @param secretKey  剧集标识（如 "ch45apamw"）
     * @param timestamp  时间戳（毫秒）
     * @return 32位十六进制签名
     */
    public static String generateSignature(String dataid, String secretKey, long timestamp) {
        try {
            String message = dataid + ":" + timestamp + ":" + secretKey;
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(
                    secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] hash = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b & 0xff));
            }
            return hex.substring(0, 32);
        } catch (Exception e) {
            throw new RuntimeException("签名生成失败", e);
        }
    }

    /**
     * k 参数生成（XOR + Base64）
     *
     * 算法：k = base64(playKey XOR "nbmovie2024secretkey")
     * 其中 playKey 是页面中 userlink 字段（用户标识加密值）
     *
     * @param playKey userlink 值（从页面 x-data 提取）
     * @return Base64 编码的 k 参数
     */
    public static String generateK(String playKey) {
        byte[] keyBytes = playKey.getBytes(StandardCharsets.UTF_8);
        byte[] secretBytes = SECRET_KEY.getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[keyBytes.length];
        for (int i = 0; i < keyBytes.length; i++) {
            result[i] = (byte) (keyBytes[i] ^ secretBytes[i % secretBytes.length]);
        }
        // return Base64.getEncoder().encodeToString(result);
        // [BUG修复] java.util.Base64.getEncoder()需要API 26+, 改用android.util.Base64兼容所有版本
        return Base64.encodeToString(result, Base64.NO_WRAP);
    }

    /**
     * 从播放接口响应中提取 m3u8 地址
     */
    private String extractM3u8Url(String json) {
        // 简单 JSON 解析，避免引入额外依赖
        // 查找 "url":"https://..." 模式
        Matcher m = Pattern.compile("\"url\":\"(https?://[^\"]+\\.m3u8[^\"]*)\"").matcher(json);
        if (m.find()) return m.group(1);

        // 尝试匹配任何 m3u8 URL
        m = Pattern.compile("(https?://[^\"\\s]+\\.m3u8[^\"\\s]*)").matcher(json);
        if (m.find()) return m.group(1);

        // 匹配第一个非 "1" 的 url 值
        m = Pattern.compile("\"url\":\"(https?://[^\"]+)\"").matcher(json);
        while (m.find()) {
            String url = m.group(1);
            if (!url.equals("1") && !url.isEmpty()) return url;
        }

        return "";
    }
}

