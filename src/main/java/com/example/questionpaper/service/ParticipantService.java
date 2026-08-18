package com.example.questionpaper.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.questionpaper.entity.Participant;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface ParticipantService extends IService<Participant> {

    /**
     * 从 Excel 导入白名单（先清空再导入）
     *
     * @param file Excel 文件
     * @return 导入结果：{total: 总数, success: 成功数, failed: 失败数, errors: [{row, name, idCard, reason}]}
     */
    Map<String, Object> importFromExcel(MultipartFile file);

    /**
     * 查询所有白名单
     */
    List<Participant> listAll();

    /**
     * 清空所有白名单
     */
    void clearAll();

    /**
     * 校验姓名+身份证号是否在白名单中，返回详细校验结果
     * 校验规则：
     *   1. 姓名+身份证号都匹配 → PASS
     *   2. 姓名匹配但身份证号不匹配 → ID_CARD_MISMATCH
     *   3. 身份证号匹配但姓名不匹配 → NAME_MISMATCH
     *   4. 两者都不匹配 → BOTH_MISMATCH
     *
     * @param name   姓名
     * @param idCard 身份证号（自动 trim、转大写 X）
     * @return 校验结果枚举
     */
    WhiteListCheckResult validateByNameAndIdCard(String name, String idCard);
}
