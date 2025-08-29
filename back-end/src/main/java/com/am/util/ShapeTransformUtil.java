package com.am.util;

import com.am.entity.Canvas;
import com.am.entity.Shape;

import java.util.List;

/**
 * 图形变换工具类
 */
public class ShapeTransformUtil {

    /**
     * 应用变换到目标形状
     */
    public static void applyTransform(Shape target, Shape source) {
        if (target == null || source == null) {
            return;
        }

        // 应用位置变换
        target.setX(source.getX());
        target.setY(source.getY());
        target.setX1(source.getX1());
        target.setY1(source.getY1());

        // 应用旋转和缩放
        target.setRotation(source.getRotation());
        target.setScaleX(source.getScaleX());
        target.setScaleY(source.getScaleY());
    }

    /**
     * 在画布中查找并更新形状
     */
    public static boolean updateShapeInCanvas(List<Canvas> canvasList, String cid, Shape newShape) {
        for (Canvas canvas : canvasList) {
            if (canvas.getName().equals(cid)) {
                List<Shape> shapes = canvas.getShapes();
                for (int i = 0; i < shapes.size(); i++) {
                    Shape shape = shapes.get(i);
                    // 简单比较
                    if (shape.equals(newShape)) {
                        applyTransform(shape, newShape);
                        return true;
                    }
                }
            }
        }
        return false;
    }
}