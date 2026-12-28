package com.mynote.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mynote.entity.Question;

/**
 * 题目服务接口
 */
public interface IQuestionService extends IService<Question> {
    // 可扩展自定义方法，如根据题库ID获取题目（不含答案）
}