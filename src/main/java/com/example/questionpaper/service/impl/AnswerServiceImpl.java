package com.example.questionpaper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.questionpaper.entity.Answer;
import com.example.questionpaper.entity.AnswerDetail;
import com.example.questionpaper.entity.AnswerOption;
import com.example.questionpaper.entity.Option;
import com.example.questionpaper.mapper.AnswerDetailMapper;
import com.example.questionpaper.mapper.AnswerMapper;
import com.example.questionpaper.mapper.AnswerOptionMapper;
import com.example.questionpaper.mapper.OptionMapper;
import com.example.questionpaper.service.AnswerService;
import com.example.questionpaper.service.ParticipantService;
import com.example.questionpaper.service.WhiteListCheckResult;
import com.example.questionpaper.util.IdCardUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AnswerServiceImpl extends ServiceImpl<AnswerMapper, Answer> implements AnswerService {

    private static final Logger log = LoggerFactory.getLogger(AnswerServiceImpl.class);

    private final AnswerDetailMapper answerDetailMapper;
    private final AnswerOptionMapper answerOptionMapper;
    private final OptionMapper optionMapper;
    private final ParticipantService participantService;
    private final JdbcTemplate jdbcTemplate;

    public AnswerServiceImpl(AnswerDetailMapper answerDetailMapper,
                             AnswerOptionMapper answerOptionMapper,
                             OptionMapper optionMapper,
                             ParticipantService participantService,
                             JdbcTemplate jdbcTemplate) {
        this.answerDetailMapper = answerDetailMapper;
        this.answerOptionMapper = answerOptionMapper;
        this.optionMapper = optionMapper;
        this.participantService = participantService;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 兜底：确保 answer.id_card 列存在。
     * 若 DatabaseUpgrader 启动时因任何原因未成功执行，此处做最后一次补救。
     */
    private void ensureIdCardColumn() {
        try {
            Integer cnt = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.COLUMNS " +
                            "WHERE TABLE_SCHEMA = DATABASE() " +
                            "AND TABLE_NAME = 'answer' " +
                            "AND COLUMN_NAME = 'id_card'",
                    Integer.class);
            if (cnt != null && cnt > 0) return;
            log.warn("[AnswerServiceImpl] answer 缺少 id_card 列，兜底执行 ALTER");
            jdbcTemplate.execute("ALTER TABLE answer ADD COLUMN id_card VARCHAR(18) COMMENT '答题人身份证号' AFTER name");
            log.info("[AnswerServiceImpl] answer.id_card 列添加成功");
        } catch (Exception e) {
            log.error("[AnswerServiceImpl] 兜底 ALTER answer.id_card 失败，请手动执行 SQL", e);
            throw new RuntimeException("answer 表缺少 id_card 列，请手动执行：ALTER TABLE answer ADD COLUMN id_card VARCHAR(18) COMMENT '答题人身份证号' AFTER name");
        }
    }

    @Override
    @Transactional
    public Long createAnswer(String name, String idCard, Long deptId, Integer questionVersion) {
        ensureIdCardColumn();
        Answer answer = new Answer();
        answer.setName(name != null ? name.trim() : null);
        String normalizedIdCard = idCard != null && !idCard.trim().isEmpty() ? idCard.trim().toUpperCase() : null;
        answer.setIdCard(normalizedIdCard);
        answer.setDeptId(deptId);
        answer.setStatus("visited");
        answer.setQuestionVersion(questionVersion);
        answer.setCreatedTime(LocalDateTime.now());
        answer.setUpdatedTime(LocalDateTime.now());

        // 软校验：仅记日志，不阻断创建（submit 阶段会严格校验）
        if (normalizedIdCard != null && !IdCardUtil.isValid(normalizedIdCard)) {
            log.warn("[CreateAnswer] 身份证号格式异常（不阻断）：name={}, idCard={}", answer.getName(), normalizedIdCard);
        }

        baseMapper.insert(answer);
        return answer.getId();
    }

    @Override
    @Transactional
    public void saveAnswerDetail(Long answerId, List<Map<String, Object>> answers) {
        Answer answerRecord = baseMapper.selectById(answerId);
        if (answerRecord == null) {
            throw new IllegalStateException("ANSWER_NOT_FOUND::答题记录不存在，请刷新页面重新填写");
        }

        QueryWrapper<AnswerDetail> detailWrapper = new QueryWrapper<>();
        detailWrapper.eq("answer_id", answerId);
        List<AnswerDetail> existingDetails = answerDetailMapper.selectList(detailWrapper);
        for (AnswerDetail detail : existingDetails) {
            QueryWrapper<AnswerOption> optionWrapper = new QueryWrapper<>();
            optionWrapper.eq("answer_detail_id", detail.getId());
            answerOptionMapper.delete(optionWrapper);
        }
        answerDetailMapper.delete(detailWrapper);

        // 批量查询所有题目的"其他"选项，避免循环内 N+1
        Set<Long> questionIds = new HashSet<>();
        for (Map<String, Object> item : answers) {
            questionIds.add(Long.valueOf(item.get("questionId").toString()));
        }
        Map<Long, Long> questionOtherOptionMap = new HashMap<>();
        if (!questionIds.isEmpty()) {
            QueryWrapper<Option> otherOptQw = new QueryWrapper<>();
            otherOptQw.in("question_id", questionIds);
            otherOptQw.eq("is_other", 1);
            otherOptQw.eq("is_active", 1);
            List<Option> otherOptions = optionMapper.selectList(otherOptQw);
            for (Option opt : otherOptions) {
                questionOtherOptionMap.put(opt.getQuestionId(), opt.getId());
            }
        }

        for (Map<String, Object> item : answers) {
            Long questionId = Long.valueOf(item.get("questionId").toString());
            AnswerDetail detail = new AnswerDetail();
            detail.setAnswerId(answerId);
            detail.setQuestionId(questionId);
            detail.setOtherText(item.get("otherText") != null ? item.get("otherText").toString() : null);
            detail.setCreatedTime(LocalDateTime.now());
            detail.setUpdatedTime(LocalDateTime.now());
            answerDetailMapper.insert(detail);

            Object optionIdsObj = item.get("optionIds");
            List<Object> optionIds = new ArrayList<>();
            if (optionIdsObj != null) {
                if (optionIdsObj instanceof List) {
                    optionIds = (List<Object>) optionIdsObj;
                } else if (optionIdsObj.getClass().isArray()) {
                    Object[] arr = (Object[]) optionIdsObj;
                    for (Object o : arr) optionIds.add(o);
                }
            }

            Long otherOptionId = questionOtherOptionMap.get(questionId);

            for (Object optionIdObj : optionIds) {
                Long optionId = Long.valueOf(optionIdObj.toString());
                AnswerOption answerOption = new AnswerOption();
                answerOption.setAnswerDetailId(detail.getId());
                answerOption.setOptionId(optionId);
                answerOption.setIsOther((otherOptionId != null && optionId.equals(otherOptionId)) ? 1 : 0);
                answerOptionMapper.insert(answerOption);
            }
        }

        Answer answer = baseMapper.selectById(answerId);
        if (answer != null && !"submitted".equals(answer.getStatus())) {
            answer.setStatus("saved");
            answer.setUpdatedTime(LocalDateTime.now());
            baseMapper.updateById(answer);
        }
    }

    @Override
    @Transactional
    public void submitAnswer(Long answerId, String name, String idCard) {
        ensureIdCardColumn();
        Answer answer = baseMapper.selectById(answerId);
        if (answer == null) {
            throw new IllegalStateException("ANSWER_NOT_FOUND::答题记录不存在，请刷新页面重新填写");
        }

        // 用前端传入的最新 name + idCard 更新 answer（覆盖 autoSave 创建时的旧值）
        String trimmedName = (name != null) ? name.trim() : "";
        String trimmedFrontIdCard = (idCard != null) ? idCard.trim().toUpperCase() : "";

        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (trimmedFrontIdCard.isEmpty()) {
            throw new IllegalArgumentException("身份证号不能为空");
        }

        // 统一更新 answer 的 name 和 idCard，确保与前端最新值一致
        String answerIdCard = (answer.getIdCard() != null) ? answer.getIdCard().trim().toUpperCase() : "";
        if (!trimmedName.equals(answer.getName())) {
            answer.setName(trimmedName);
        }
        if (!trimmedFrontIdCard.equals(answerIdCard)) {
            answer.setIdCard(trimmedFrontIdCard);
        }

        // 白名单校验：用前端传来的最新值
        log.info("[WhiteListCheck] 校验白名单：name=[{}], idCard=[{}]", trimmedName, trimmedFrontIdCard);
        WhiteListCheckResult checkResult = participantService.validateByNameAndIdCard(trimmedName, trimmedFrontIdCard);
        if (!checkResult.isPass()) {
            log.warn("[WhiteListCheck] 白名单校验失败：name=[{}], idCard=[{}], result={}", trimmedName, trimmedFrontIdCard, checkResult);
            throw new IllegalArgumentException(checkResult.getMessage());
        }

        answer.setStatus("submitted");
        answer.setSubmitTime(LocalDateTime.now());
        answer.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateById(answer);
    }

    @Override
    public List<Map<String, Object>> getQuestionStats(Long questionId) {
        return baseMapper.getQuestionStats(questionId);
    }

    @Override
    public List<Map<String, Object>> getOtherStats(Long questionId) {
        return baseMapper.getOtherStats(questionId);
    }

    @Override
    public Map<String, Object> getAllStats() {
        Map<String, Object> result = new HashMap<>();

        // 1. 总提交数（每人只算一次）
        List<Map<String, Object>> allAnswers = searchAll(null, null);
        Set<String> uniquePersons = new HashSet<>();
        for (Map<String, Object> a : allAnswers) {
            Object name = a.get("name");
            Object deptId = a.get("dept_id");
            if (name != null && deptId != null) {
                uniquePersons.add(name + "-" + deptId);
            }
        }
        result.put("totalCount", uniquePersons.size());

        // 2. 批量查询所有题的选项统计（2条SQL替代 N 条）
        result.put("questionStats", baseMapper.getAllQuestionStats());
        result.put("otherStats", baseMapper.getAllOtherStats());

        return result;
    }

    @Override
    public IPage<Map<String, Object>> search(String name, Long deptId, long current, long size) {
        Page<Map<String, Object>> page = new Page<>(current, size);
        return baseMapper.searchByConditionPage(page, name, deptId);
    }

    @Override
    public List<Map<String, Object>> searchAll(String name, Long deptId) {
        return baseMapper.searchByCondition(name, deptId);
    }

    @Override
    public List<Map<String, Object>> getPersonDetail(String name, Long deptId) {
        List<Map<String, Object>> answers = baseMapper.getAnswersByPerson(name, deptId, null);
        if (answers.isEmpty()) {
            return answers;
        }

        // 收集所有 answerId，批量查询详情与选项，避免 N+1
        Set<Long> answerIds = new HashSet<>();
        for (Map<String, Object> map : answers) {
            Long answerId = map.get("answer_id") != null
                    ? Long.valueOf(map.get("answer_id").toString())
                    : (map.get("id") != null ? Long.valueOf(map.get("id").toString()) : null);
            if (answerId != null) {
                answerIds.add(answerId);
            }
        }

        List<AnswerDetail> allDetails = answerDetailMapper.selectByAnswerIds(answerIds);
        Set<Long> detailIds = new java.util.HashSet<>();
        for (AnswerDetail detail : allDetails) {
            detailIds.add(detail.getId());
        }
        List<AnswerOption> allOptions = answerOptionMapper.selectByAnswerDetailIds(detailIds);

        // 按 answer_detail_id 分组 optionIds
        Map<Long, List<Long>> detailOptionMap = new HashMap<>();
        for (AnswerOption opt : allOptions) {
            detailOptionMap.computeIfAbsent(opt.getAnswerDetailId(), k -> new ArrayList<>()).add(opt.getOptionId());
        }

        // 按 answer_id 分组详情
        Map<Long, List<Map<String, Object>>> answerDetailMap = new HashMap<>();
        for (AnswerDetail detail : allDetails) {
            Map<String, Object> detailMap = new HashMap<>();
            detailMap.put("id", detail.getId());
            detailMap.put("questionId", detail.getQuestionId());
            detailMap.put("otherText", detail.getOtherText());
            detailMap.put("optionIds", detailOptionMap.getOrDefault(detail.getId(), new ArrayList<>()));
            answerDetailMap.computeIfAbsent(detail.getAnswerId(), k -> new ArrayList<>()).add(detailMap);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> map : answers) {
            Map<String, Object> answerMap = new HashMap<>(map);
            Long answerId = map.get("answer_id") != null
                    ? Long.valueOf(map.get("answer_id").toString())
                    : (map.get("id") != null ? Long.valueOf(map.get("id").toString()) : null);
            answerMap.put("details", answerDetailMap.getOrDefault(answerId, new ArrayList<>()));
            result.add(answerMap);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> exportAll() {
        return baseMapper.exportAll();
    }
}
