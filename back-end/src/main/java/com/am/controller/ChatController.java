package com.am.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import okhttp3.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestBody;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:10087") // 允许前端跨域访问
public class ChatController {
    public static final String hostUrl = "https://spark-api.xf-yun.com/v3.5/chat";
    public static final String appid = "6b64ab2b";
    public static final String apiSecret = "NjNmZmIzMGUyOTRlZmUxYTU4NTkzNGRj";
    public static final String apiKey = "db11a6a4d26b8b75f679788fb508a49d";

    private static final Map<String, List<RoleContent>> userHistoryMap = new ConcurrentHashMap<>();
    private static final Map<String, String> userAnswerMap = new ConcurrentHashMap<>();
    private static final Gson gson = new Gson();

    @PostMapping("/ask")
    public Map<String, Object> askQuestion(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        String userId = request.get("userId");
        String question = request.get("question");

        try {
            List<RoleContent> historyList = userHistoryMap.computeIfAbsent(userId, k -> new ArrayList<>());

            // 添加用户问题到历史
            RoleContent userQuestion = new RoleContent();
            userQuestion.setRole("user");
            userQuestion.setContent(question);
            historyList.add(userQuestion);

            // 调用星火API
            String answer = callSparkAPI(question, historyList, userId);

            // 将AI回答转换为Markdown格式
            String markdownAnswer = convertToMarkdown(answer);

            // 添加AI回答到历史
            RoleContent aiAnswer = new RoleContent();
            aiAnswer.setRole("assistant");
            aiAnswer.setContent(answer);
            historyList.add(aiAnswer);

            // 限制历史记录大小
            if (historyList.size() > 10) {
                historyList.remove(0);
                historyList.remove(1);
            }

            response.put("answer", answer);
            response.put("markdown", answer); // 这里可以添加额外的Markdown处理
            response.put("history", historyList);

        } catch (Exception e) {
            response.put("error", "请求处理异常: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    // 简单Markdown转换方法
    private String convertToMarkdown(String answer) {
        // 处理标题
        answer = answer.replaceAll("^(#+\\s+.+)$", "<h1>$1</h1>")
                .replaceAll("(?m)^(##+\\s+.+)$", "<h2>$1</h2>");

        // 处理列表
        answer = answer.replaceAll("(?m)^(\\s*[-*+]\\s+.+)$", "<ul><li>$1</li></ul>");

        // 处理代码块
        answer = answer.replaceAll("(?s)```(.+?)```", "<pre><code>$1</code></pre>");

        // 处理行内代码
        answer = answer.replaceAll("`(.+?)`", "<code>$1</code>");

        // 处理链接
        answer = answer.replaceAll("\\[(.+?)\\]\\((.+?)\\)", "<a href=\"$2\">$1</a>");

        // 处理图片
        answer = answer.replaceAll("!\\[(.+?)\\]\\((.+?)\\)", "<img src=\"$2\" alt=\"$1\">");

        // 处理粗体和斜体
        answer = answer.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>")
                .replaceAll("\\*(.+?)\\*", "<em>$1</em>");

        return answer;
    }

    private String callSparkAPI(String question, List<RoleContent> historyList, String userId) throws Exception {
        String authUrl = getAuthUrl(hostUrl, apiKey, apiSecret);
        OkHttpClient client = new OkHttpClient.Builder().build();
        String url = authUrl.toString().replace("http://", "ws://").replace("https://", "wss://");
        Request request = new Request.Builder().url(url).build();

        final String[] answer = {""};
        final boolean[] isFinished = {false};

        WebSocket webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                try {
                    JSONObject requestJson = new JSONObject();

                    // header参数
                    JSONObject header = new JSONObject();
                    header.put("app_id", appid);
                    header.put("uid", userId);

                    // parameter参数
                    JSONObject parameter = new JSONObject();
                    JSONObject chat = new JSONObject();
                    chat.put("domain", "generalv2");
                    chat.put("temperature", 0.5);
                    chat.put("max_tokens", 4096);
                    parameter.put("chat", chat);

                    // payload参数
                    JSONObject payload = new JSONObject();
                    JSONObject message = new JSONObject();
                    JSONArray text = new JSONArray();

                    // 添加历史对话
                    if (historyList.size() > 0) {
                        for (RoleContent tempRoleContent : historyList) {
                            text.add(JSON.toJSON(tempRoleContent));
                        }
                    }

                    // 添加当前问题
                    RoleContent roleContent = new RoleContent();
                    roleContent.role = "user";
                    roleContent.content = question;
                    text.add(JSON.toJSON(roleContent));

                    message.put("text", text);
                    payload.put("message", message);

                    requestJson.put("header", header);
                    requestJson.put("parameter", parameter);
                    requestJson.put("payload", payload);

                    webSocket.send(requestJson.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                JsonParse myJsonParse = gson.fromJson(text, JsonParse.class);
                if (myJsonParse.header.code != 0) {
                    System.out.println("发生错误，错误码为：" + myJsonParse.header.code);
                    System.out.println("本次请求的sid为：" + myJsonParse.header.sid);
                    webSocket.close(1000, "");
                    return;
                }

                List<Text> textList = myJsonParse.payload.choices.text;
                for (Text temp : textList) {
                    answer[0] += temp.content;
                }

                if (myJsonParse.header.status == 2) {
                    isFinished[0] = true;
                    webSocket.close(1000, "");
                }
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                try {
                    if (null != response) {
                        int code = response.code();
                        System.out.println("onFailure code:" + code);
                        System.out.println("onFailure body:" + response.body().string());
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

        // 等待响应完成
        while (!isFinished[0]) {
            Thread.sleep(200);
        }

        return answer[0];
    }

    @GetMapping("/history")
    public Map<String, Object> getHistory(@RequestParam String userId) {
        Map<String, Object> response = new HashMap<>();
        List<RoleContent> historyList = userHistoryMap.getOrDefault(userId, new ArrayList<>());
        response.put("history", historyList);
        return response;
    }

    // 鉴权方法
    public static String getAuthUrl(String hostUrl, String apiKey, String apiSecret) throws Exception {
        URL url = new URL(hostUrl);
        SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("GMT"));
        String date = format.format(new Date());

        String preStr = "host: " + url.getHost() + "\n" +
                "date: " + date + "\n" +
                "GET " + url.getPath() + " HTTP/1.1";

        Mac mac = Mac.getInstance("hmacsha256");
        SecretKeySpec spec = new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "hmacsha256");
        mac.init(spec);

        byte[] hexDigits = mac.doFinal(preStr.getBytes(StandardCharsets.UTF_8));
        String sha = Base64.getEncoder().encodeToString(hexDigits);

        String authorization = String.format("api_key=\"%s\", algorithm=\"%s\", headers=\"%s\", signature=\"%s\"",
                apiKey, "hmac-sha256", "host date request-line", sha);

        HttpUrl httpUrl = Objects.requireNonNull(HttpUrl.parse("https://" + url.getHost() + url.getPath())).newBuilder()
                .addQueryParameter("authorization", Base64.getEncoder().encodeToString(authorization.getBytes(StandardCharsets.UTF_8)))
                .addQueryParameter("date", date)
                .addQueryParameter("host", url.getHost())
                .build();

        return httpUrl.toString();
    }

    // 内部类
    static class JsonParse {
        Header header;
        Payload payload;
    }

    static class Header {
        int code;
        int status;
        String sid;
    }

    static class Payload {
        Choices choices;
    }

    static class Choices {
        List<Text> text;
    }

    static class Text {
        String role;
        String content;
    }

    static class RoleContent {
        String role;
        String content;

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }
}