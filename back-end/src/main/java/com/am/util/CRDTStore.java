package com.am.util;/**
 * @projectName: collaboration-multiuser
 * @package: com.am.util
 * @className: CRDTStore
 * @author: mlqj
 * @description:
 */

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 *@Author: zdh
 *@CreateTime: 2025-05-16
 *@Description:
 *@Version: 0.1
 */
@Component
public class CRDTStore {
    private ConcurrentHashMap<String, String> store = new ConcurrentHashMap<>();

    public void update(String key, String value, long timestamp) {
        store.merge(key, value, (oldValue, newValue) ->
                Long.parseLong(oldValue.split(":")[1]) > Long.parseLong(newValue.split(":")[1]) ? oldValue : newValue);
    }
    public String get(String key) {
        return store.get(key);
    }
}
