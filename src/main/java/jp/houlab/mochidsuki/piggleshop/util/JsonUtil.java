package jp.houlab.mochidsuki.piggleshop.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 軽量JSON処理ユーティリティ。
 * 外部ライブラリ依存なしでJSON変換を行う。
 */
public class JsonUtil {

    /**
     * MapをJSON文字列に変換する。
     */
    @SuppressWarnings("unchecked")
    public static String toJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("\"").append(escapeJson(entry.getKey())).append("\":");
            sb.append(valueToJson(entry.getValue()));
        }
        sb.append("}");
        return sb.toString();
    }

    /**
     * JSON文字列をMapに変換する（簡易パーサー）。
     */
    public static Map<String, Object> fromJson(String json) {
        Map<String, Object> result = new HashMap<>();
        if (json == null || json.isEmpty()) {
            return result;
        }

        json = json.trim();
        if (!json.startsWith("{") || !json.endsWith("}")) {
            return result;
        }

        // 外側の{}を除去
        json = json.substring(1, json.length() - 1).trim();
        if (json.isEmpty()) {
            return result;
        }

        // キー・バリューペアをパース
        int pos = 0;
        while (pos < json.length()) {
            // キーを取得（"key"の形式）
            int keyStart = json.indexOf('"', pos);
            if (keyStart < 0) break;
            int keyEnd = json.indexOf('"', keyStart + 1);
            if (keyEnd < 0) break;
            String key = json.substring(keyStart + 1, keyEnd);

            // :をスキップ
            int colonPos = json.indexOf(':', keyEnd);
            if (colonPos < 0) break;
            pos = colonPos + 1;

            // 値を取得
            while (pos < json.length() && Character.isWhitespace(json.charAt(pos))) pos++;
            if (pos >= json.length()) break;

            Object value;
            char c = json.charAt(pos);
            if (c == '"') {
                // 文字列
                int valueEnd = findStringEnd(json, pos);
                value = json.substring(pos + 1, valueEnd);
                pos = valueEnd + 1;
            } else if (c == '{') {
                // ネストしたオブジェクト
                int valueEnd = findObjectEnd(json, pos);
                value = fromJson(json.substring(pos, valueEnd + 1));
                pos = valueEnd + 1;
            } else if (c == '[') {
                // 配列
                int valueEnd = findArrayEnd(json, pos);
                value = parseArray(json.substring(pos, valueEnd + 1));
                pos = valueEnd + 1;
            } else if (c == 't' || c == 'f') {
                // boolean
                if (json.substring(pos).startsWith("true")) {
                    value = true;
                    pos += 4;
                } else {
                    value = false;
                    pos += 5;
                }
            } else if (c == 'n') {
                // null
                value = null;
                pos += 4;
            } else {
                // 数値
                int valueEnd = pos;
                while (valueEnd < json.length() &&
                       (Character.isDigit(json.charAt(valueEnd)) ||
                        json.charAt(valueEnd) == '.' ||
                        json.charAt(valueEnd) == '-')) {
                    valueEnd++;
                }
                String numStr = json.substring(pos, valueEnd);
                if (numStr.contains(".")) {
                    value = Double.parseDouble(numStr);
                } else {
                    value = Long.parseLong(numStr);
                }
                pos = valueEnd;
            }

            result.put(key, value);

            // 次のカンマをスキップ
            while (pos < json.length() &&
                   (json.charAt(pos) == ',' || Character.isWhitespace(json.charAt(pos)))) {
                pos++;
            }
        }

        return result;
    }

    @SuppressWarnings("unchecked")
    private static String valueToJson(Object value) {
        if (value == null) {
            return "null";
        } else if (value instanceof String) {
            return "\"" + escapeJson((String) value) + "\"";
        } else if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        } else if (value instanceof Map) {
            return toJson((Map<String, Object>) value);
        } else if (value instanceof List) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Object item : (List<?>) value) {
                if (!first) sb.append(",");
                first = false;
                sb.append(valueToJson(item));
            }
            sb.append("]");
            return sb.toString();
        }
        return "\"" + escapeJson(value.toString()) + "\"";
    }

    private static String escapeJson(String text) {
        if (text == null) return "";
        return text
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }

    private static int findStringEnd(String json, int start) {
        int pos = start + 1;
        while (pos < json.length()) {
            char c = json.charAt(pos);
            if (c == '\\') {
                pos += 2; // エスケープ文字をスキップ
            } else if (c == '"') {
                return pos;
            } else {
                pos++;
            }
        }
        return json.length() - 1;
    }

    private static int findObjectEnd(String json, int start) {
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') depth++;
            else if (c == '}') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return json.length() - 1;
    }

    private static int findArrayEnd(String json, int start) {
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '[') depth++;
            else if (c == ']') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return json.length() - 1;
    }

    private static List<Object> parseArray(String json) {
        List<Object> result = new ArrayList<>();
        json = json.substring(1, json.length() - 1).trim();
        if (json.isEmpty()) return result;

        // 簡易的な配列パース（文字列のみ対応）
        int pos = 0;
        while (pos < json.length()) {
            while (pos < json.length() && Character.isWhitespace(json.charAt(pos))) pos++;
            if (pos >= json.length()) break;

            char c = json.charAt(pos);
            if (c == '"') {
                int end = findStringEnd(json, pos);
                result.add(json.substring(pos + 1, end));
                pos = end + 1;
            } else {
                // 数値など
                int end = pos;
                while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != ']') {
                    end++;
                }
                String val = json.substring(pos, end).trim();
                if (!val.isEmpty()) {
                    try {
                        result.add(Long.parseLong(val));
                    } catch (NumberFormatException e) {
                        try {
                            result.add(Double.parseDouble(val));
                        } catch (NumberFormatException e2) {
                            result.add(val);
                        }
                    }
                }
                pos = end;
            }

            while (pos < json.length() && (json.charAt(pos) == ',' || Character.isWhitespace(json.charAt(pos)))) {
                pos++;
            }
        }

        return result;
    }
}
