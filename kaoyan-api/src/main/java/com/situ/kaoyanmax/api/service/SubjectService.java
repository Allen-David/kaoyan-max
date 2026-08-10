package com.situ.kaoyanmax.api.service;

import com.situ.kaoyanmax.model.entity.Chapter;
import com.situ.kaoyanmax.model.entity.Subject;

import java.util.List;

/**
 * 科目/章节服务（字典数据，带 Redis 缓存）
 */
public interface SubjectService {

    List<Subject> listSubjects();

    List<Chapter> listChapters(Long subjectId);

    /** 清除科目/章节缓存（管理端维护时调用） */
    void clearCache(Long subjectId);
}
