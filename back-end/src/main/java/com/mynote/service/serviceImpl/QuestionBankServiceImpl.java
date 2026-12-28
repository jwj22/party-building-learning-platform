package com.mynote.service.serviceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mynote.entity.QuestionBank;
import com.mynote.mapper.QuestionBankMapper;
import com.mynote.service.IQuestionBankService;
import org.springframework.stereotype.Service;

@Service
public class QuestionBankServiceImpl extends ServiceImpl<QuestionBankMapper, QuestionBank> implements IQuestionBankService {
}