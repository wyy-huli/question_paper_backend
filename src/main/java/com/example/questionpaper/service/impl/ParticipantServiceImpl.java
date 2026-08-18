package com.example.questionpaper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.questionpaper.entity.Participant;
import com.example.questionpaper.mapper.ParticipantMapper;
import com.example.questionpaper.service.ParticipantService;
import com.example.questionpaper.service.WhiteListCheckResult;
import com.example.questionpaper.util.IdCardUtil;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;

@Service
public class ParticipantServiceImpl extends ServiceImpl<ParticipantMapper, Participant> implements ParticipantService {

    @Override
    @Transactional
    public Map<String, Object> importFromExcel(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> errors = new ArrayList<>();
        int total = 0;
        int success = 0;
        int failed = 0;

        // 1. 先清空所有白名单
        baseMapper.delete(null);

        // 2. 解析 Excel
        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            int rowNum = 0;
            for (Row row : sheet) {
                rowNum++;
                // 跳过表头（第1行）
                if (rowNum == 1) continue;

                String name = getCellString(row.getCell(0));
                String idCard = getCellString(row.getCell(1));

                // 跳过空行
                if ((name == null || name.trim().isEmpty()) && (idCard == null || idCard.trim().isEmpty())) {
                    continue;
                }

                total++;

                // 格式校验
                if (name == null || name.trim().isEmpty()) {
                    failed++;
                    errors.add(buildError(rowNum, name, idCard, "姓名为空"));
                    continue;
                }
                if (idCard == null || idCard.trim().isEmpty()) {
                    failed++;
                    errors.add(buildError(rowNum, name, idCard, "身份证号为空"));
                    continue;
                }
                String trimmedIdCard = idCard.trim().toUpperCase();
                if (!IdCardUtil.isValid(trimmedIdCard)) {
                    failed++;
                    errors.add(buildError(rowNum, name, trimmedIdCard, "身份证号格式错误"));
                    continue;
                }

                // 插入
                try {
                    Participant p = new Participant();
                    p.setName(name.trim());
                    p.setIdCard(trimmedIdCard);
                    p.setCreatedTime(java.time.LocalDateTime.now());
                    baseMapper.insert(p);
                    success++;
                } catch (Exception e) {
                    failed++;
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("Duplicate")) {
                        errors.add(buildError(rowNum, name, trimmedIdCard, "重复数据"));
                    } else {
                        errors.add(buildError(rowNum, name, trimmedIdCard, msg != null ? msg : "插入失败"));
                    }
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Excel 解析失败：" + (e.getMessage() != null ? e.getMessage() : "请检查文件格式"));
        }

        result.put("total", total);
        result.put("success", success);
        result.put("failed", failed);
        result.put("errors", errors);
        return result;
    }

    private Map<String, Object> buildError(int row, String name, String idCard, String reason) {
        Map<String, Object> m = new HashMap<>();
        m.put("row", row);
        m.put("name", name);
        m.put("idCard", idCard);
        m.put("reason", reason);
        return m;
    }

    private String getCellString(Cell cell) {
        if (cell == null) return null;
        // Use DataFormatter to preserve cell display value without precision loss
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell);
    }

    @Override
    public List<Participant> listAll() {
        QueryWrapper<Participant> qw = new QueryWrapper<>();
        qw.orderByDesc("created_time");
        return baseMapper.selectList(qw);
    }

    @Override
    @Transactional
    public void clearAll() {
        baseMapper.delete(null);
    }

    @Override
    public WhiteListCheckResult validateByNameAndIdCard(String name, String idCard) {
        if (name == null || idCard == null) return WhiteListCheckResult.BOTH_MISMATCH;
        String trimmedName = name.trim();
        String trimmedIdCard = idCard.trim().toUpperCase();
        if (trimmedName.isEmpty() || trimmedIdCard.isEmpty()) return WhiteListCheckResult.BOTH_MISMATCH;

        // 单次查询：匹配 name 或 id_card 的所有记录
        QueryWrapper<Participant> qw = new QueryWrapper<>();
        qw.eq("name", trimmedName).or().eq("id_card", trimmedIdCard);
        List<Participant> matches = baseMapper.selectList(qw);

        if (matches.isEmpty()) {
            return WhiteListCheckResult.BOTH_MISMATCH;
        }

        boolean nameMatched = false;
        boolean idCardMatched = false;
        boolean bothMatched = false;
        for (Participant p : matches) {
            boolean nm = p.getName().equals(trimmedName);
            boolean ic = p.getIdCard().equals(trimmedIdCard);
            if (nm && ic) {
                bothMatched = true;
                break;
            }
            if (nm) nameMatched = true;
            if (ic) idCardMatched = true;
        }

        if (bothMatched) return WhiteListCheckResult.PASS;
        if (nameMatched) return WhiteListCheckResult.ID_CARD_MISMATCH;
        if (idCardMatched) return WhiteListCheckResult.NAME_MISMATCH;
        return WhiteListCheckResult.BOTH_MISMATCH;
    }
}
