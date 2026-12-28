package com.mynote.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mynote.entity.AnswerRecord;
import com.mynote.entity.QuestionBank;
import com.mynote.mapper.AnswerRecordMapper;
import com.mynote.service.IAnswerRecordService;
import com.mynote.service.IQuestionBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnswerRecordServiceImpl extends ServiceImpl<AnswerRecordMapper, AnswerRecord> implements IAnswerRecordService {

    @Autowired
    private IQuestionBankService bankService;

    @Override
    public List<AnswerRecord> getUserHistoryWithBankName(Integer userId) {
        // 1. 查询用户的所有答题记录，按开始时间倒序
        LambdaQueryWrapper<AnswerRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnswerRecord::getUserId, userId)
                .orderByDesc(AnswerRecord::getStartTime);
        List<AnswerRecord> records = this.list(wrapper);
        if (records.isEmpty()) {
            return records;
        }

        // 2. 收集所有题库ID
        List<Integer> bankIds = records.stream()
                .map(AnswerRecord::getBankId)
                .distinct()
                .collect(Collectors.toList());

        // 3. 批量查询题库信息
        List<QuestionBank> banks = bankService.listByIds(bankIds);
        Map<Integer, String> bankNameMap = banks.stream()
                .collect(Collectors.toMap(QuestionBank::getId, QuestionBank::getName));

        // 4. 为每条记录设置题库名称
        for (AnswerRecord record : records) {
            String bankName = bankNameMap.get(record.getBankId());
            record.setBankName(bankName);
        }
        return records;
    }
}