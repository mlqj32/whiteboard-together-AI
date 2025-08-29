package com.am.controller;

import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesis;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisParam;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisResult;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:10087") // 允许前端跨域访问
public class AIController {

    @PostMapping("/draw")
    public ResponseEntity<Map<String, Object>> drawImage(@RequestBody Map<String, String> request) {
        String prompt = request.get("prompt");
        String size = request.get("width") + "*" + request.get("height");

        Map<String, Object> response = new HashMap<>();

        try {
            ImageSynthesisParam param = ImageSynthesisParam.builder()
                    .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                    .model("wanx2.1-t2i-turbo")
                    .prompt(prompt)
                    .n(1)
                    .size(size)
                    .build();

            ImageSynthesis imageSynthesis = new ImageSynthesis();
            ImageSynthesisResult result = imageSynthesis.call(param);

            if (result.getOutput() != null && !result.getOutput().getResults().isEmpty()) {
                String imageUrl = (String) result.getOutput().getResults().get(0).get("url");
                response.put("success", true);
                response.put("imageUrl", imageUrl);
            } else {
                response.put("success", false);
                response.put("message", "未生成图像");
            }
        } catch (ApiException | NoApiKeyException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}