package com.example.questionpaper.util;

/**
 * 身份证号校验工具
 * 支持 18 位中国大陆身份证号：格式校验 + 校验位算法校验
 */
public class IdCardUtil {

    private static final int[] WEIGHT_FACTOR = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
    private static final char[] CHECK_CODE = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};

    /**
     * 校验身份证号是否合法
     *
     * @param idCard 身份证号
     * @return true=合法 false=不合法
     */
    public static boolean isValid(String idCard) {
        if (idCard == null) return false;
        String s = idCard.trim().toUpperCase();
        if (s.length() != 18) return false;

        for (int i = 0; i < 17; i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        char last = s.charAt(17);
        boolean lastOk = (last >= '0' && last <= '9') || last == 'X';
        if (!lastOk) return false;

        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += (s.charAt(i) - '0') * WEIGHT_FACTOR[i];
        }
        char expected = CHECK_CODE[sum % 11];
        return expected == last;
    }
}
