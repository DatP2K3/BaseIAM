package com.online.pdai.support.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;

import jakarta.servlet.http.HttpServletRequest;

import com.online.pdai.model.ClientInfo;

public final class ClientInfoUtils {

    private ClientInfoUtils() {}

    public static ClientInfo extract(HttpServletRequest request) {
        if (request == null) {
            return new ClientInfo(null, null, StringPool.UNKNOWN, StringPool.UNKNOWN, StringPool.UNKNOWN, null);
        }

        String ip = resolveClientIp(request);
        String userAgent = request.getHeader(StringPool.USER_AGENT);

        String os = parseOs(userAgent);
        String browser = parseBrowser(userAgent);
        String device = parseDevice(userAgent);

        return new ClientInfo(ip, null, device, browser, os, userAgent);
    }

    private static String resolveClientIp(HttpServletRequest request) {
        String forwarded = firstHeaderValue(request, StringPool.X_FORWARDED_FOR);
        if (forwarded != null) {
            int commaIndex = forwarded.indexOf(StringPool.COMMA);
            return normalizeIp(
                    commaIndex > 0 ? forwarded.substring(0, commaIndex).trim() : forwarded.trim());
        }

        String realIp = firstHeaderValue(request, StringPool.X_REAL_IP);
        if (realIp != null) {
            return normalizeIp(realIp.trim());
        }

        return normalizeIp(request.getRemoteAddr());
    }

    private static String normalizeIp(String ip) {
        if (ip == null) {
            return null;
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "127.0.0.1";
        }
        try {
            return InetAddress.getByName(ip).getHostAddress();
        } catch (UnknownHostException ex) {
            return ip;
        }
    }

    private static String firstHeaderValue(HttpServletRequest request, String headerName) {
        String value = request.getHeader(headerName);
        if (value == null || value.isBlank()) {
            return null;
        }
        return value;
    }

    private static String parseOs(String userAgent) {
        if (userAgent == null) {
            return StringPool.UNKNOWN;
        }

        String ua = userAgent.toLowerCase();
        if (ua.contains("windows")) {
            return StringPool.OS_WINDOWS;
        }
        if (ua.contains("mac os x") && !ua.contains("iphone") && !ua.contains("ipad")) {
            return StringPool.OS_MAC;
        }
        if (ua.contains("android")) {
            return StringPool.OS_ANDROID;
        }
        if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ios")) {
            return StringPool.OS_IOS;
        }
        if (ua.contains("linux")) {
            return StringPool.OS_LINUX;
        }
        return StringPool.UNKNOWN;
    }

    private static String parseBrowser(String userAgent) {
        if (userAgent == null) {
            return StringPool.UNKNOWN;
        }

        String ua = userAgent.toLowerCase();
        if (ua.contains("edg/")) {
            return StringPool.BROWSER_EDGE;
        }
        if (ua.contains("opr/") || ua.contains("opera")) {
            return StringPool.BROWSER_OPERA;
        }
        if (ua.contains("chrome/") && !ua.contains("edg/") && !ua.contains("opr/")) {
            return StringPool.BROWSER_CHROME;
        }
        if (ua.contains("safari/") && !ua.contains("chrome/")) {
            return StringPool.BROWSER_SAFARI;
        }
        if (ua.contains("firefox/")) {
            return StringPool.BROWSER_FIREFOX;
        }
        if (ua.contains("msie") || ua.contains("trident/")) {
            return StringPool.BROWSER_IE;
        }
        return StringPool.UNKNOWN;
    }

    private static String parseDevice(String userAgent) {
        if (userAgent == null) {
            return StringPool.UNKNOWN;
        }

        String ua = userAgent.toLowerCase();
        if (ua.contains("mobile") || ua.contains("iphone") || ua.contains("android")) {
            return StringPool.DEVICE_MOBILE;
        }
        if (ua.contains("ipad") || ua.contains("tablet")) {
            return StringPool.DEVICE_TABLET;
        }
        return StringPool.DEVICE_DESKTOP;
    }
}
