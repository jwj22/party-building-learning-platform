package com.mynote.controller;

import com.mynote.dto.SubmitDTO;
import com.mynote.entity.*;
import com.mynote.service.*;
import com.mynote.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/answer")
public class AnswerController {

    @Autowired
    private IAnswerRecordService recordService;
    @Autowired
    private IAnswerDetailService detailService;
    @Autowired
    private IQuestionService questionService;
    @Autowired
    private IQuestionBankService bankService;

    /**
     * 开始答题：创建一条记录，返回 recordId
     */
    @PostMapping("/start")
    public Result start(@RequestBody Map<String, Integer> params, HttpServletRequest request) {
        Integer bankId = params.get("bankId");
        if (bankId == null) {
            return Result.error("缺少 bankId 参数");
        }

        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        // 检查题库是否存在且启用
        QuestionBank bank = bankService.getById(bankId);
        if (bank == null || bank.getStatus() != 1) {
            return Result.error("题库不可用");
        }

        AnswerRecord record = new AnswerRecord();
        record.setUserId(userId);
        record.setBankId(bankId);
        record.setStartTime(new Date());
        record.setStatus(0); // 未提交
        recordService.save(record);
        return Result.success(record.getId());
    }

    /**
     * 提交答案并计算得分
     */
    @PostMapping("/submit")
    @Transactional(rollbackFor = Exception.class)
    public Result submit(@RequestBody SubmitDTO submitDTO, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Integer recordId = submitDTO.getRecordId();

        AnswerRecord record = recordService.getById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            return Result.error("无权限或记录不存在");
        }
        if (record.getStatus() == 1) {
            return Result.error("该答题已提交过，不可重复提交");
        }

        // 获取题库所有题目
        List<Question> questions = questionService.lambdaQuery()
                .eq(Question::getBankId, record.getBankId())
                .list();
        int totalScore = questions.stream().mapToInt(Question::getScore).sum();
        int userScore = 0;
        List<AnswerDetail> details = new ArrayList<>();

        for (Question q : questions) {
            String userAnswer = submitDTO.getAnswerMap().get(q.getId());
            boolean correct = checkAnswer(q, userAnswer);
            int score = correct ? q.getScore() : 0;
            userScore += score;

            AnswerDetail detail = new AnswerDetail();
            detail.setRecordId(recordId);
            detail.setQuestionId(q.getId());
            detail.setUserAnswer(userAnswer);
            detail.setIsCorrect(correct ? 1 : 0);
            detail.setScore(score);
            details.add(detail);
        }

        // 批量保存详情
        detailService.saveBatch(details);

        // 更新主记录
        record.setEndTime(new Date());
        record.setTotalScore(totalScore);
        record.setUserScore(userScore);
        record.setStatus(1);
        recordService.updateById(record);

        // 返回得分和总分
        Map<String, Integer> result = new HashMap<>();
        result.put("userScore", userScore);
        result.put("totalScore", totalScore);
        return Result.success(result);
    }

    /**
     * 判题逻辑
     */
    private boolean checkAnswer(Question q, String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            return false;
        }
        if (q.getType() == 1) { // 单选
            return q.getAnswer().equals(userAnswer);
        } else if (q.getType() == 2) { // 多选（答案用逗号分隔，忽略顺序）
            Set<String> correctSet = Arrays.stream(q.getAnswer().split(","))
                    .map(String::trim)
                    .collect(Collectors.toSet());
            Set<String> userSet = Arrays.stream(userAnswer.split(","))
                    .map(String::trim)
                    .collect(Collectors.toSet());
            return correctSet.equals(userSet);
        } else { // 判断题
            return q.getAnswer().equalsIgnoreCase(userAnswer);
        }
    }

    /**
     * 获取用户的答题历史
     */
    @GetMapping("/history")
    public Result history(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        List<AnswerRecord> records = recordService.lambdaQuery()
                .eq(AnswerRecord::getUserId, userId)
                .orderByDesc(AnswerRecord::getStartTime)
                .list();
        // 可补充题库名称等信息
        for (AnswerRecord record : records) {
            QuestionBank bank = bankService.getById(record.getBankId());
            if (bank != null) {
                record.setBankName(bank.getName()); // 需在 AnswerRecord 中添加 bankName 字段（非持久化）
            }
        }
        return Result.success(records);
    }

    /**
     * 获取某次答题的详细结果（错题集等）
     */
    @GetMapping("/detail/{recordId}")
    public Result detail(@PathVariable Integer recordId, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        AnswerRecord record = recordService.getById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            System.out.println("当前userId: " + userId + ", 记录中的userId: " + (record != null ? record.getUserId() : "null"));
            return Result.error("无权限查看");
        }
        List<AnswerDetail> details = detailService.lambdaQuery()
                .eq(AnswerDetail::getRecordId, recordId)
                .list();
        // 关联题目信息
        List<Map<String, Object>> result = new ArrayList<>();
        for (AnswerDetail detail : details) {
            Question q = questionService.getById(detail.getQuestionId());
            Map<String, Object> map = new HashMap<>();
            map.put("questionId", q.getId());
            map.put("content", q.getContent());
            map.put("userAnswer", detail.getUserAnswer());
            map.put("correctAnswer", q.getAnswer());
            map.put("isCorrect", detail.getIsCorrect());
            map.put("score", detail.getScore());
            result.add(map);
        }
        return Result.success(result);
    }
}