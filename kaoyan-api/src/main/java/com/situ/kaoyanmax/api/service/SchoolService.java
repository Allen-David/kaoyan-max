package com.situ.kaoyanmax.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.model.dto.SchoolQueryDTO;
import com.situ.kaoyanmax.model.entity.School;
import com.situ.kaoyanmax.model.entity.ScoreLine;
import com.situ.kaoyanmax.model.vo.SchoolVO;

import java.util.List;

public interface SchoolService extends IService<School> {

    /** 院校分页查询（keyword 模糊 name，精确 province/level/type；返回 majorCount，不返回 majors） */
    PageResult<SchoolVO> page(SchoolQueryDTO query);

    /** 院校详情（含 majorCount 与 majors） */
    SchoolVO detail(Long id);

    /** 历年分数线查询（条件可选，按 year 倒序） */
    List<ScoreLine> scoreLines(Long schoolId, Long majorId, Integer year);

    /** 院校对比（按 ids 查询，转 VO 含 majorCount） */
    List<SchoolVO> compare(List<Long> ids);

    /** 收藏院校（去重） */
    void favorite(Long schoolId);

    /** 取消收藏院校 */
    void cancelFavorite(Long schoolId);

    /** 我的院校收藏分页 */
    PageResult<School> myFavorites(PageQuery query);
}
