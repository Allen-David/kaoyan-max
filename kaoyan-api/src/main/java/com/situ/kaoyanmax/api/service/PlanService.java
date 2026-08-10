package com.situ.kaoyanmax.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.model.dto.CheckInDTO;
import com.situ.kaoyanmax.model.dto.PlanDTO;
import com.situ.kaoyanmax.model.entity.Plan;
import com.situ.kaoyanmax.model.entity.PlanTask;
import com.situ.kaoyanmax.model.vo.CheckInStatVO;

import java.util.List;

/**
 * 学习计划与打卡服务
 */
public interface PlanService extends IService<Plan> {

    /** 创建计划（当前用户，status=0） */
    Long create(PlanDTO dto);

    /** 修改计划（校验归属） */
    void update(Long id, PlanDTO dto);

    /** 删除计划（校验归属） */
    void delete(Long id);

    /** 我的计划分页（按 createTime desc） */
    PageResult<Plan> page(PageQuery query);

    /** 计划详情（校验归属） */
    Plan detail(Long id);

    /** 某计划的任务列表（按 taskDate asc） */
    List<PlanTask> tasks(Long planId);

    /** 标记任务完成（done=1，校验任务所属计划的归属） */
    void doneTask(Long taskId);

    /** 每日打卡 */
    void checkIn(CheckInDTO dto);

    /** 打卡统计 */
    CheckInStatVO stats();
}
