package com.mynote.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.mynote.entity.AnswerDetail;

/**
 * 答题详情服务接口
 */
public interface IAnswerDetailService extends IService<AnswerDetail> {
    // 可扩展自定义方法，如批量保存、查询某次答题的详情等
}