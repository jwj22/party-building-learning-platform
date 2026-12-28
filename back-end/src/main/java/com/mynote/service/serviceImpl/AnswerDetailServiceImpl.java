package com.mynote.service.serviceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mynote.entity.AnswerDetail;
import com.mynote.mapper.AnswerDetailMapper;
import com.mynote.service.IAnswerDetailService;
import org.springframework.stereotype.Service;

@Service
public class AnswerDetailServiceImpl extends ServiceImpl<AnswerDetailMapper, AnswerDetail> implements IAnswerDetailService {
}