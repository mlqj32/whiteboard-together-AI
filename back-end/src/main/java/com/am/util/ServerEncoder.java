package com.am.util;

import com.am.entity.Shape;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;

import javax.websocket.EncodeException;
import javax.websocket.Encoder;
import javax.websocket.EndpointConfig;

/**
 * webStock的编码器
 * 为了能够传递对象
 */
public class ServerEncoder implements Encoder.Text<Shape>{

    @Override
    public String encode(Shape shape) throws EncodeException {
        try {
            /*
             * 这里是重点，只需要返回Object序列化后的json字符串就行
             * 你也可以使用gosn，fastJson来序列化。
             */
            JsonMapper jsonMapper = new JsonMapper();
            return jsonMapper.writeValueAsString(shape);

        } catch ( JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }

    }

    @Override
    public void init(EndpointConfig endpointConfig) {

    }

    @Override
    public void destroy() {

    }
}
