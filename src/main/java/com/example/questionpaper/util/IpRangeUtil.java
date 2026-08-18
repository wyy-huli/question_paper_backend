package com.example.questionpaper.util;

import javax.servlet.http.HttpServletRequest;

/**
 * IP 地址处理与 CIDR 网段匹配工具
 */
public class IpRangeUtil {

    /**
     * 从请求中获取客户端真实 IP（经 IPv6→IPv4 转换）
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return convertToIpv4(ip);
    }

    /**
     * 将 IPv6 地址转换为 IPv4 地址
     */
    public static String convertToIpv4(String ip) {
        if (ip == null || ip.isEmpty()) {
            return ip;
        }
        // IPv6 本地回环
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "127.0.0.1";
        }
        // IPv4-mapped IPv6 地址，如 ::ffff:192.168.1.1
        if (ip.toLowerCase().startsWith("::ffff:")) {
            String ipv4 = ip.substring(7);
            if (ipv4.contains(":")) {
                // ::ffff:0:192.168.1.1 格式
                int lastColon = ipv4.lastIndexOf(":");
                ipv4 = ipv4.substring(lastColon + 1);
            }
            return ipv4;
        }
        return ip;
    }

    /**
     * 校验 CIDR 格式是否合法
     */
    public static boolean isValidCidr(String cidr) {
        if (cidr == null || cidr.isEmpty()) {
            return false;
        }
        if (!cidr.matches("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}/\\d{1,2}$")) {
            return false;
        }
        try {
            String[] parts = cidr.split("/");
            String ip = parts[0];
            int prefix = Integer.parseInt(parts[1]);
            if (prefix < 0 || prefix > 32) {
                return false;
            }
            String[] octets = ip.split("\\.");
            for (String octet : octets) {
                int val = Integer.parseInt(octet);
                if (val < 0 || val > 255) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 判断 IPv4 地址是否落在指定 CIDR 网段内
     *
     * @param ip   IPv4 地址，如 "157.8.90.15"
     * @param cidr CIDR 网段，如 "157.8.90.0/27"
     * @return true=在网段内
     */
    public static boolean isInRange(String ip, String cidr) {
        if (ip == null || cidr == null || ip.isEmpty() || cidr.isEmpty()) {
            return false;
        }
        try {
            long ipLong = ipToLong(ip);
            String[] parts = cidr.split("/");
            long network = ipToLong(parts[0]);
            int prefix = Integer.parseInt(parts[1]);
            long mask = 0xFFFFFFFFL << (32 - prefix);
            return (ipLong & mask) == (network & mask);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 将 IPv4 地址转为 32 位无符号长整数
     */
    public static long ipToLong(String ip) {
        String[] parts = ip.split("\\.");
        long result = 0;
        for (int i = 0; i < 4; i++) {
            result = (result << 8) | Integer.parseInt(parts[i]);
        }
        return result & 0xFFFFFFFFL;
    }

    /**
     * 将 32 位无符号长整数转为 IPv4 地址
     */
    public static String longToIp(long ip) {
        return String.format("%d.%d.%d.%d",
                (ip >> 24) & 0xFF,
                (ip >> 16) & 0xFF,
                (ip >> 8) & 0xFF,
                ip & 0xFF);
    }
}
