package com.github.dsquare68.gym.sdui;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tiny helpers for writing SDUI trees as plain maps (the SPI is JSON-library
 * free). Keys keep insertion order so the JSON reads like the docs.
 */
final class SduiNodes {

    private SduiNodes() {
    }

    /** {@code {"type": type, k1: v1, k2: v2, ...}}; null values are left out. */
    static Map<String, Object> node(String type, Object... keyValues) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("type", type);
        return with(node, keyValues);
    }

    /** A plain object with no type, e.g. an action or a visibleWhen condition. */
    static Map<String, Object> obj(Object... keyValues) {
        return with(new LinkedHashMap<>(), keyValues);
    }

    static List<Object> list(Object... items) {
        return List.of(items);
    }

    private static Map<String, Object> with(Map<String, Object> map, Object... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("keyValues must come in pairs");
        }
        for (int i = 0; i < keyValues.length; i += 2) {
            if (keyValues[i + 1] != null) {
                map.put((String) keyValues[i], keyValues[i + 1]);
            }
        }
        return map;
    }
}
