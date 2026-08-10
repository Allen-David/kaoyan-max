package com.situ.kaoyanmax.api.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.situ.kaoyanmax.api.mapper.CheckInMapper;
import com.situ.kaoyanmax.api.mapper.PlanMapper;
import com.situ.kaoyanmax.api.mapper.PlanTaskMapper;
import com.situ.kaoyanmax.api.service.PlanService;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.context.UserContext;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.dto.CheckInDTO;
import com.situ.kaoyanmax.model.dto.PlanDTO;
import com.situ.kaoyanmax.model.entity.CheckIn;
import com.situ.kaoyanmax.model.entity.Plan;
import com.situ.kaoyanmax.model.entity.PlanTask;
import com.situ.kaoyanmax.model.vo.CheckInStatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanServiceImpl extends ServiceImpl<PlanMapper, Plan> implements PlanService {

    private final PlanTaskMapper planTaskMapper;
    private final CheckInMapper checkInMapper;

    @Override
    public Long create(PlanDTO dto) {
        Plan plan = new Plan();
        BeanUtil.copyProperties(dto, plan);
        plan.setUserId(UserContext.getUserId());
        plan.setStatus(0);
        save(plan);
        return plan.getId();
    }

    @Override
    public void update(Long id, PlanDTO dto) {
        Plan exists = getById(id);
        if (exists == null || !exists.getUserId().equals(UserContext.getUserId())) {
            throw new BizException(ResultCode.PLAN_NOT_EXIST);
        }
        Plan plan = new Plan();
        BeanUtil.copyProperties(dto, plan);
        plan.setId(id);
        updateById(plan);
    }

    @Override
    public void delete(Long id) {
        Plan exists = getById(id);
        if (exists == null || !exists.getUserId().equals(UserContext.getUserId())) {
            throw new BizException(ResultCode.PLAN_NOT_EXIST);
        }
        removeById(id);
    }

    @Override
    public PageResult<Plan> page(PageQuery query) {
        Long userId = UserContext.getUserId();
        Page<Plan> page = new Page<>(query.getPage(), query.getSize());
        IPage<Plan> result = page(page, new LambdaQueryWrapper<Plan>()
                .eq(Plan::getUserId, userId)
                .orderByDesc(Plan::getCreateTime));
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    @Override
    public Plan detail(Long id) {
        Plan plan = getById(id);
        if (plan == null || !plan.getUserId().equals(UserContext.getUserId())) {
            throw new BizException(ResultCode.PLAN_NOT_EXIST);
        }
        return plan;
    }

    @Override
    public List<PlanTask> tasks(Long planId) {
        return planTaskMapper.selectList(new LambdaQueryWrapper<PlanTask>()
                .eq(PlanTask::getPlanId, planId)
                .orderByAsc(PlanTask::getTaskDate));
    }

    @Override
    public void doneTask(Long taskId) {
        PlanTask task = planTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        Plan plan = getById(task.getPlanId());
        if (plan == null || !plan.getUserId().equals(UserContext.getUserId())) {
            throw new BizException(ResultCode.PLAN_NOT_EXIST);
        }
        task.setDone(1);
        planTaskMapper.updateById(task);
    }

    @Override
    public void checkIn(CheckInDTO dto) {
        Long userId = UserContext.getUserId();
        Plan plan = getById(dto.getPlanId());
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BizException(ResultCode.PLAN_NOT_EXIST);
        }
        LocalDate today = LocalDate.now();
        Long count = checkInMapper.selectCount(new LambdaQueryWrapper<CheckIn>()
                .eq(CheckIn::getUserId, userId)
                .eq(CheckIn::getPlanId, dto.getPlanId())
                .eq(CheckIn::getCheckDate, today));
        if (count != null && count > 0) {
            throw new BizException(ResultCode.ALREADY_CHECK_IN);
        }
        CheckIn checkIn = new CheckIn();
        checkIn.setUserId(userId);
        checkIn.setPlanId(dto.getPlanId());
        checkIn.setCheckDate(today);
        checkIn.setStudyDuration(dto.getStudyDuration());
        checkIn.setMemo(dto.getMemo());
        checkInMapper.insert(checkIn);
    }

    @Override
    public CheckInStatVO stats() {
        Long userId = UserContext.getUserId();
        LocalDate today = LocalDate.now();

        Long totalDays = checkInMapper.selectCount(new LambdaQueryWrapper<CheckIn>()
                .eq(CheckIn::getUserId, userId));

        List<CheckIn> list = checkInMapper.selectList(new LambdaQueryWrapper<CheckIn>()
                .eq(CheckIn::getUserId, userId)
                .orderByDesc(CheckIn::getCheckDate));

        long continuousDays = 0;
        LocalDate cursor = today;
        for (CheckIn c : list) {
            if (c.getCheckDate().equals(cursor)) {
                continuousDays++;
                cursor = cursor.minusDays(1);
            } else {
                break;
            }
        }

        long totalDuration = list.stream()
                .mapToLong(c -> c.getStudyDuration() == null ? 0 : c.getStudyDuration())
                .sum();

        boolean todayChecked = list.stream()
                .anyMatch(c -> today.equals(c.getCheckDate()));

        CheckInStatVO vo = new CheckInStatVO();
        vo.setTotalDays(totalDays);
        vo.setContinuousDays(continuousDays);
        vo.setTotalDuration(totalDuration);
        vo.setTodayChecked(todayChecked);
        return vo;
    }
}
