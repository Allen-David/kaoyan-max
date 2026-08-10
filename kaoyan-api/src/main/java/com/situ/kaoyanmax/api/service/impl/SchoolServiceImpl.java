package com.situ.kaoyanmax.api.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.situ.kaoyanmax.api.mapper.FavoriteSchoolMapper;
import com.situ.kaoyanmax.api.mapper.MajorMapper;
import com.situ.kaoyanmax.api.mapper.ScoreLineMapper;
import com.situ.kaoyanmax.api.mapper.SchoolMapper;
import com.situ.kaoyanmax.api.service.SchoolService;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.context.UserContext;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.dto.SchoolQueryDTO;
import com.situ.kaoyanmax.model.entity.FavoriteSchool;
import com.situ.kaoyanmax.model.entity.Major;
import com.situ.kaoyanmax.model.entity.School;
import com.situ.kaoyanmax.model.entity.ScoreLine;
import com.situ.kaoyanmax.model.vo.SchoolVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SchoolServiceImpl extends ServiceImpl<SchoolMapper, School> implements SchoolService {

    private final MajorMapper majorMapper;
    private final ScoreLineMapper scoreLineMapper;
    private final FavoriteSchoolMapper favoriteSchoolMapper;

    @Override
    public PageResult<SchoolVO> page(SchoolQueryDTO query) {
        LambdaQueryWrapper<School> wrapper = new LambdaQueryWrapper<School>()
                .like(StringUtils.hasText(query.getKeyword()), School::getName, query.getKeyword())
                .eq(StringUtils.hasText(query.getProvince()), School::getProvince, query.getProvince())
                .eq(query.getLevel() != null, School::getLevel, query.getLevel())
                .eq(StringUtils.hasText(query.getType()), School::getType, query.getType())
                .orderByDesc(School::getCreateTime);
        Page<School> page = new Page<>(query.getPage(), query.getSize());
        IPage<School> result = page(page, wrapper);

        List<SchoolVO> records = result.getRecords().stream()
                .map(s -> toVO(s, false))
                .collect(Collectors.toList());
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), records);
    }

    @Override
    public SchoolVO detail(Long id) {
        School school = getById(id);
        if (school == null) {
            throw new BizException(ResultCode.SCHOOL_NOT_EXIST);
        }
        return toVO(school, true);
    }

    @Override
    public List<ScoreLine> scoreLines(Long schoolId, Long majorId, Integer year) {
        LambdaQueryWrapper<ScoreLine> wrapper = new LambdaQueryWrapper<ScoreLine>()
                .eq(ScoreLine::getSchoolId, schoolId)
                .eq(majorId != null, ScoreLine::getMajorId, majorId)
                .eq(year != null, ScoreLine::getYear, year)
                .orderByDesc(ScoreLine::getYear);
        return scoreLineMapper.selectList(wrapper);
    }

    @Override
    public List<SchoolVO> compare(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        List<School> schools = listByIds(ids);
        return schools.stream()
                .map(s -> toVO(s, false))
                .collect(Collectors.toList());
    }

    @Override
    public void favorite(Long schoolId) {
        Long userId = UserContext.getUserId();
        Long count = favoriteSchoolMapper.selectCount(new LambdaQueryWrapper<FavoriteSchool>()
                .eq(FavoriteSchool::getUserId, userId)
                .eq(FavoriteSchool::getSchoolId, schoolId));
        if (count != null && count > 0) {
            return;
        }
        FavoriteSchool fav = new FavoriteSchool();
        fav.setUserId(userId);
        fav.setSchoolId(schoolId);
        favoriteSchoolMapper.insert(fav);
    }

    @Override
    public void cancelFavorite(Long schoolId) {
        Long userId = UserContext.getUserId();
        favoriteSchoolMapper.delete(new LambdaQueryWrapper<FavoriteSchool>()
                .eq(FavoriteSchool::getUserId, userId)
                .eq(FavoriteSchool::getSchoolId, schoolId));
    }

    @Override
    public PageResult<School> myFavorites(PageQuery query) {
        Long userId = UserContext.getUserId();
        Page<FavoriteSchool> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<FavoriteSchool> wrapper = new LambdaQueryWrapper<FavoriteSchool>()
                .eq(FavoriteSchool::getUserId, userId)
                .orderByDesc(FavoriteSchool::getCreateTime);
        IPage<FavoriteSchool> result = favoriteSchoolMapper.selectPage(page, wrapper);

        List<Long> schoolIds = result.getRecords().stream()
                .map(FavoriteSchool::getSchoolId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(schoolIds)) {
            return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), Collections.emptyList());
        }
        List<School> schools = listByIds(schoolIds);
        // 保持收藏列表的顺序
        Map<Long, School> schoolMap = schools.stream()
                .collect(Collectors.toMap(School::getId, s -> s));
        List<School> ordered = schoolIds.stream()
                .map(schoolMap::get)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), ordered);
    }

    /** 转换为 VO，withMajors 控制是否填充专业列表 */
    private SchoolVO toVO(School school, boolean withMajors) {
        SchoolVO vo = new SchoolVO();
        BeanUtil.copyProperties(school, vo);
        Long count = majorMapper.selectCount(new LambdaQueryWrapper<Major>()
                .eq(Major::getSchoolId, school.getId()));
        vo.setMajorCount(count == null ? 0 : count.intValue());
        if (withMajors) {
            List<Major> majors = majorMapper.selectList(new LambdaQueryWrapper<Major>()
                    .eq(Major::getSchoolId, school.getId()));
            vo.setMajors(majors.stream().map(m -> {
                SchoolVO.MajorVO mv = new SchoolVO.MajorVO();
                BeanUtil.copyProperties(m, mv);
                return mv;
            }).collect(Collectors.toList()));
        }
        return vo;
    }
}
