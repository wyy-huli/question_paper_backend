package com.example.questionpaper.service;

/**
 * 白名单校验结果
 * 对应4种校验场景，每种场景附带用户可读的提示信息
 */
public enum WhiteListCheckResult {

    /** 姓名和身份证号都匹配 */
    PASS(null),

    /** 姓名匹配但身份证号不匹配 */
    ID_CARD_MISMATCH("ID_CARD_MISMATCH::身份证号码不正确"),

    /** 身份证号匹配但姓名不匹配 */
    NAME_MISMATCH("NAME_MISMATCH::姓名不正确"),

    /** 姓名和身份证号都不在白名单 */
    BOTH_MISMATCH("NOT_IN_WHITELIST::不在本次答题名单内");

    private final String message;

    WhiteListCheckResult(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public boolean isPass() {
        return this == PASS;
    }
}
