package com.am.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 服务器响应给客户端的对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OperateResp implements Serializable {

    /**
     * 状态码
     */
    Integer code = 200;

    /**
     * 操作类型
     */
    String type;

    /**
     * 画布id
     */
    String cid;

    /**
     * 房间id
     */
    String rid;

    /**
     * 房间中的画布列表
     */
    List<Canvas> canvasList;

    /**
     * 用户id
     */
    String uid;

    String message;

    int userCount;


}
