package com.situ.kaoyanmax.api.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.situ.kaoyanmax.api.mapper.ChapterMapper;
import com.situ.kaoyanmax.api.mapper.SubjectMapper;
import com.situ.kaoyanmax.api.service.SubjectService;
import com.situ.kaoyanmax.common.constant.RedisConstants;
import com.situ.kaoyanmax.model.entity.Chapter;
import com.situ.kaoyanmax.model.entity.Subject;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectServiceImpl implements SubjectService {

    private final SubjectMapper subjectMapper;
    private final ChapterMapper chapterMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public List<Subject> listSubjects() {
        // Cache Aside：先查缓存，miss 查库回写
        Object cached = redisTemplate.opsForValue().get(RedisConstants.SUBJECT_LIST_KEY);
        if (cached instanceof List<?> list) {
            @SuppressWarnings("unchecked")
            List<Subject> result = (List<Subject>) list;
            return result;
        }
        List<Subject> subjects = subjectMapper.selectList(new LambdaQueryWrapper<Subject>()
                .orderByAsc(Subject::getSortNo));
        redisTemplate.opsForValue().set(RedisConstants.SUBJECT_LIST_KEY, subjects);
        return subjects;
    }

    @Override
    public List<Chapter> listChapters(Long subjectId) {
        String key = RedisConstants.CHAPTER_LIST_PREFIX + subjectId;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof List<?> list) {
            @SuppressWarnings("unchecked")
            List<Chapter> result = (List<Chapter>) list;
            return result;
        }
        List<Chapter> chapters = chapterMapper.selectList(new LambdaQueryWrapper<Chapter>()
                .eq(Chapter::getSubjectId, subjectId)
                .orderByAsc(Chapter::getSortNo));
        redisTemplate.opsForValue().set(key, chapters, Duration.ofHours(2));
        return chapters;
    }

    @Override
    public void clearCache(Long subjectId) {
        redisTemplate.delete(RedisConstants.SUBJECT_LIST_KEY);
        if (subjectId != null) {
            redisTemplate.delete(RedisConstants.CHAPTER_LIST_PREFIX + subjectId);
        }
    }
}
