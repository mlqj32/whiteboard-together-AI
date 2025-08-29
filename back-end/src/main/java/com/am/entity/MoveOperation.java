package com.am.entity;/**
 * @projectName: collaboration-multiuser
 * @package: com.am.entity
 * @className: MoveOperation
 * @author: mlqj
 * @description:
 */

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *@Author: zdh
 *@CreateTime: 2025-05-16
 *@Description:
 *@Version: 0.1
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MoveOperation {
    private String elementId;
    private float x, y; // 目标位置
    private float dx, dy; // 位移
    private long timestamp;
    public MoveOperation(String id,float x,float dx,float y,float dy){
        id = elementId;
        x = this.x;
        y = this.y;
        dx = this.dx;
        dy = this.dy;
    }

    public MoveOperation(String elementId, float v, float v1) {
    }
}
