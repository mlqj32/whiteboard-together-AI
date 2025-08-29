package com.am.util;

import com.am.entity.Shape;

import java.util.List;
import java.util.Stack;

/**
 * 单个用户操作列表结构体
 */
public class UserShapes {
    /**
     * 用户的操作列表
     */
    List<Shape> list;

    /**
     * 用来存放用户撤销的操作
     */
    Stack<Shape> stack;

    public UserShapes(List<Shape> list, Stack<Shape> stack) {
        this.list = list;
        this.stack = stack;
    }
}
