package com.mynote.controller;

import com.mynote.entity.Question;
import com.mynote.entity.QuestionBank;
import com.mynote.service.IQuestionBankService;
import com.mynote.service.IQuestionService;
import com.mynote.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/question")
public class QuestionController {

    @Autowired
    private IQuestionService questionService;
    @Autowired
    private IQuestionBankService bankService;

    /**
     * 获取题库的所有题目（答题时使用，不返回答案）
     */
    @GetMapping("/list/{bankId}")
    public Result listByBank(@PathVariable Integer bankId) {
        List<Question> questions = questionService.lambdaQuery()
                .eq(Question::getBankId, bankId)
                .list();
        // 移除答案字段
        for (Question q : questions) {
            q.setAnswer(null);
        }
        return Result.success(questions);
    }

    /**
     * 添加题目（仅题库创建者可操作）
     */
    @PostMapping("/add")
    public Result add(@RequestBody Question question, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        QuestionBank bank = bankService.getById(question.getBankId());
        if (bank == null) {
            return Result.error("题库不存在");
        }
        if (!bank.getCreateUserId().equals(userId)) {
            return Result.error("无权限添加题目");
        }
        // 对多选题答案进行排序
        question.setAnswer(sortMultiAnswer(question.getAnswer(), question.getType()));
        question.setId(null);
        question.setCreateTime(new Date());
        questionService.save(question);
        return Result.success();
    }

    /**
     * 更新题目（仅题库创建者可操作）
     */
    @PutMapping("/update")
    public Result update(@RequestBody Question question, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Question exist = questionService.getById(question.getId());
        if (exist == null) {
            return Result.error("题目不存在");
        }
        QuestionBank bank = bankService.getById(exist.getBankId());
        if (!bank.getCreateUserId().equals(userId)) {
            return Result.error("无权限修改");
        }
        // 对多选题答案进行排序
        question.setAnswer(sortMultiAnswer(question.getAnswer(), question.getType()));
        questionService.updateById(question);
        return Result.success();
    }

    /**
     * 删除题目
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Question exist = questionService.getById(id);
        if (exist == null) {
            return Result.error("题目不存在");
        }
        QuestionBank bank = bankService.getById(exist.getBankId());
        if (!bank.getCreateUserId().equals(userId)) {
            return Result.error("无权限删除");
        }
        questionService.removeById(id);
        return Result.success();
    }

    /**
     * 对多选题答案进行字母排序（例如 "C,A,B" -> "A,B,C"）
     * @param answer 原始答案字符串
     * @param type 题目类型
     * @return 排序后的答案（非多选题保持不变）
     */
    private String sortMultiAnswer(String answer, Integer type) {
        if (type == 2 && answer != null && !answer.trim().isEmpty()) {
            String[] letters = answer.split(",");
            // 去除可能的空格并排序
            List<String> sorted = Arrays.stream(letters)
                    .map(String::trim)
                    .sorted()
                    .collect(Collectors.toList());
            return String.join(",", sorted);
        }
        return answer;
    }
}