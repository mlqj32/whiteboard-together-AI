package com.am.controller;

import com.alibaba.fastjson.JSON;
import com.am.entity.OperateReq;
import com.am.entity.Room;
import com.am.entity.Shape;
import com.am.service.WebsocketHandler;
import com.am.util.Constants;
import com.am.util.ServerEncoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketMessage;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;

//encoders添加编码器 ， 为了能够传递对象
@ServerEndpoint(value = "/websocket", encoders = {ServerEncoder.class})
@Component
@Slf4j
public class WebsocketController {

    private static final WebsocketHandler websocketHandler;

    static {
        websocketHandler = new WebsocketHandler();
    }

    /**
     * 连接成功
     */
    @OnOpen
    public void onOpen(Session session) {
        log.info("open: " + String.valueOf(session));
    }

    /**
     * 客户端向服务端发送消息
     *
     * @param session
     * @param message
     */
    @OnMessage
    public void onMessage(Session session, String message) {
        OperateReq req = JSON.parseObject(message, OperateReq.class);
        // 新增对变换操作的处理
        if (Constants.OP_TRANSFORM.equals(req.getType())) {
            // 直接转发变换操作，不需要额外处理
            websocketHandler.FractionalTreatment(session, req);
            return;
        }
        websocketHandler.FractionalTreatment(session, req);
    }
  /*  @OnMessage
    public void onMessage(Session session,Object message) {
        log.info("前端向后端发消息");
        websocketHandler.FractionalTreatment(session,message);
    }*/


    /**
     * 连接关闭
     *
     * @param session
     */
    @OnClose
    public void onClose(Session session) {
        log.info("onclose:" + session);
        // 调用处理关闭的方法
        websocketHandler.handleClose(session);
    }

    /**
     * 发送错误时接收的方法
     *
     * @param error
     */
    @OnError
    public void onError(Throwable error) {
        log.info("err: " + String.valueOf(error));
    }


}
