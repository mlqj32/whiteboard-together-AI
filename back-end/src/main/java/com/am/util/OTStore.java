package com.am.util;/**
 * @projectName: collaboration-multiuser
 * @package: com.am.util
 * @className: OperationTransformer
 * @author: mlqj
 * @description:
 */

import com.am.entity.MoveOperation;
import org.springframework.stereotype.Component;

/**
 *@Author: zdh
 *@CreateTime: 2025-05-16
 *@Description:
 *@Version: 0.1
 */
@Component
public class OTStore {
    public static MoveOperation transform(MoveOperation op1, MoveOperation op2) {
        if (op1.getTimestamp() < op2.getTimestamp()) {
            // 调整第一个操作的位移值
            return new MoveOperation(op1.getElementId(), op1.getX() + op2.getDx(), op1.getY() + op2.getDy());
        } else {
            // 调整第二个操作的位移值
            return new MoveOperation(op2.getElementId(), op2.getX() + op1.getDx(), op2.getY() + op1.getDy());
        }
    }
}

