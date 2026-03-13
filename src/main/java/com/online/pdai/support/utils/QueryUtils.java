package com.online.pdai.support.utils;

public class QueryUtils {
    public static String getFullStringParam(String keyword) {
        if (keyword == null) {
            return "%";
        }
        return StringPool.PERCENT + keyword.trim().toLowerCase() + StringPool.PERCENT;
    }

    public static String createDefaultOrderQuery() {
        return " order by e." + StringPool.LAST_MODIFIED_AT + " " + StringPool.DESC;
    }
}
