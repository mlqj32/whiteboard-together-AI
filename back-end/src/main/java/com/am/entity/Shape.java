package com.am.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * @Author : ArturiaMu KMUST-Stu
 * @Date : 2022/11/4 20:53
 * @Params : @param null
 * @Exception :
 * @Return :
 * @Description ：
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Shape {
    String type;
    double x;
    double y;
    double x1;
    double y1;
    /**
     * 是否填充
     */
    boolean fill;
    /**
     * 内容
     */
    String context;
    /**
     * 填充样式
     */
    String fillStyle;
    /**
     * 画笔样式
     */
    String strokeStyle;
    /**
     * 旋转角度(度)
     */
    Double rotation = 0.0;

    /**
     * X轴缩放比例
     */
    Double scaleX = 1.0;

    /**
     * Y轴缩放比例
     */
    Double scaleY = 1.0;

    // 在Shape类中添加equals和hashCode方法以确保正确比较形状
    @Override
    public boolean equals(Object o) {
        if (this == o) {return true;}
        if (o == null || getClass() != o.getClass()) {return false;}
        Shape shape = (Shape) o;
        return Double.compare(shape.x, x) == 0 &&
                Double.compare(shape.y, y) == 0 &&
                Double.compare(shape.x1, x1) == 0 &&
                Double.compare(shape.y1, y1) == 0 &&
                fill == shape.fill &&
                Objects.equals(type, shape.type) &&
                Objects.equals(context, shape.context) &&
                Objects.equals(fillStyle, shape.fillStyle) &&
                Objects.equals(strokeStyle, shape.strokeStyle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, x, y, x1, y1, fill, context, fillStyle, strokeStyle);
    }
}
