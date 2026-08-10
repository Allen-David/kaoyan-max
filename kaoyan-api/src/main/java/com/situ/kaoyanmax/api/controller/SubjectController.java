package com.situ.kaoyanmax.api.controller;

import com.situ.kaoyanmax.api.service.SubjectService;
import com.situ.kaoyanmax.common.result.Result;
import com.situ.kaoyanmax.model.entity.Chapter;
import com.situ.kaoyanmax.model.entity.Subject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "科目章节", description = "科目与章节字典")
@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;

    @Operation(summary = "科目列表")
    @GetMapping
    public Result<List<Subject>> list() {
        return Result.ok(subjectService.listSubjects());
    }

    @Operation(summary = "某科目的章节列表")
    @GetMapping("/{id}/chapters")
    public Result<List<Chapter>> chapters(@PathVariable Long id) {
        return Result.ok(subjectService.listChapters(id));
    }
}
