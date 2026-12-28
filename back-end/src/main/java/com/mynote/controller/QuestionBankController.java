package com.mynote.controller;

import com.mynote.entity.QuestionBank;
import com.mynote.service.IQuestionBankService;
import com.mynote.util.Result; // 统一返回结果封装
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/bank")
public class QuestionBankController {

    @Autowired
    private IQuestionBankService bankService;

    /**
     * 获取所有启用的题库（学生端）
     */
    @GetMapping("/list")
    public Result list() {
        List<QuestionBank> list = bankService.lambdaQuery()
                .eq(QuestionBank::getStatus, 1)
                .list();
        return Result.success(list);
    }

    /**
     * 创建题库（负责人/管理员）
     */
    @PostMapping("/create")
    public Result create(@RequestBody QuestionBank bank, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        bank.setCreateUserId(userId);
        bank.setCreateTime(new Date());
        bank.setStatus(1); // 默认启用
        bankService.save(bank);
        return Result.success();
    }

    /**
     * 更新题库（仅创建者可操作）
     */
    @PutMapping("/update")
    public Result update(@RequestBody QuestionBank bank, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        QuestionBank exist = bankService.getById(bank.getId());
        if (exist == null) {
            return Result.error("题库不存在");
        }
        if (!exist.getCreateUserId().equals(userId)) {
            return Result.error("无权限修改");
        }
        bankService.updateById(bank);
        return Result.success();
    }

    /**
     * 删除题库（仅创建者或管理员）
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        QuestionBank exist = bankService.getById(id);
        if (exist == null) {
            return Result.error("题库不存在");
        }
        if (!exist.getCreateUserId().equals(userId)) {
            return Result.error("无权限删除");
        }
        bankService.removeById(id);
        return Result.success();
    }
}