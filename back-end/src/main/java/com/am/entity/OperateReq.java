package com.am.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 操作的公告的请求
 *
 * @Author : ArturiaMu KMUST-Stu
 * @Date : 2022/11/4 21:51
 * @Params : @param null
 * @Exception :
 * @Return :
 * @Description ：
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OperateReq implements Serializable {

    /**
     * 用户名
     */
    String uid;
    /**
     * 操作类型
     */
    String type;
    /**
     * 图形
     */
    Shape shape;

    /**
     * 房间id
     */
    String rid;

    /**
     * 画布id
     */
    String cid;

    /**
     * 将要去的画布
     */
    String toCid;



    // 确保shape字段能包含变换属性
    private static final long serialVersionUID = 1L; // 兼容所有Java版本

    // 添加toString方法便于调试
    @Override
    public String toString() {
        return "OperateReq{" +
                "uid='" + uid + '\'' +
                ", type='" + type + '\'' +
                ", shape=" + shape +
                ", rid='" + rid + '\'' +
                ", cid='" + cid + '\'' +
                ", toCid='" + toCid + '\'' +
                '}';
    }
}
