package com.mynote.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mynote.entity.AnswerRecord;

import java.util.List;

/**
 * 答题记录服务接口
 */
public interface IAnswerRecordService extends IService<AnswerRecord> {

    /**
     * 获取用户的历史答题记录（包含题库名称）
     * @param userId 用户ID
     * @return 答题记录列表，每条记录已设置题库名称
     */
    List<AnswerRecord> getUserHistoryWithBankName(Integer userId);
}