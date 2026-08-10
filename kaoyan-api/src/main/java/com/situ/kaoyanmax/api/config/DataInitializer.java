package com.situ.kaoyanmax.api.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.situ.kaoyanmax.api.mapper.ChapterMapper;
import com.situ.kaoyanmax.api.mapper.OptionMapper;
import com.situ.kaoyanmax.api.mapper.QuestionMapper;
import com.situ.kaoyanmax.api.mapper.RoleMapper;
import com.situ.kaoyanmax.api.mapper.SubjectMapper;
import com.situ.kaoyanmax.api.mapper.UserMapper;
import com.situ.kaoyanmax.api.mapper.UserRoleMapper;
import com.situ.kaoyanmax.api.service.SubjectService;
import com.situ.kaoyanmax.common.constant.SecurityConstants;
import com.situ.kaoyanmax.model.entity.Chapter;
import com.situ.kaoyanmax.model.entity.Option;
import com.situ.kaoyanmax.model.entity.Question;
import com.situ.kaoyanmax.model.entity.Role;
import com.situ.kaoyanmax.model.entity.Subject;
import com.situ.kaoyanmax.model.entity.User;
import com.situ.kaoyanmax.model.entity.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动数据初始化：角色 / 默认账号 / 示例科目章节题目
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleMapper roleMapper;
    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final SubjectMapper subjectMapper;
    private final ChapterMapper chapterMapper;
    private final QuestionMapper questionMapper;
    private final OptionMapper optionMapper;
    private final SubjectService subjectService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedRoles();
        seedUser("admin", "admin123", "管理员", 9999, SecurityConstants.ROLE_ADMIN);
        seedUser("student", "123456", "考研学员", 100, SecurityConstants.ROLE_STUDENT);
        seedSubjects();
        subjectService.clearCache(null);
        log.info("[数据初始化] 默认账号：admin/admin123（管理员）、student/123456（学生）");
    }

    private void seedRoles() {
        seedRole(SecurityConstants.ROLE_ADMIN, "管理员");
        seedRole(SecurityConstants.ROLE_STUDENT, "学生");
    }

    private void seedRole(String code, String name) {
        Long count = roleMapper.selectCount(new LambdaQueryWrapper<Role>().eq(Role::getCode, code));
        if (count == 0) {
            Role role = new Role();
            role.setCode(code);
            role.setName(name);
            roleMapper.insert(role);
        }
    }

    private void seedUser(String username, String rawPassword, String nickname, int points, String roleCode) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count > 0) {
            return;
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(nickname);
        user.setGender(0);
        user.setStatus(0);
        user.setPoints(points);
        userMapper.insert(user);

        Role role = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, roleCode));
        if (role != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(role.getId());
            userRoleMapper.insert(userRole);
        }
    }

    private void seedSubjects() {
        if (subjectMapper.selectCount(null) > 0) {
            return;
        }
        String[][] subjects = {{"政治", "ZZ", "1"}, {"英语一", "YY1", "2"}, {"数学一", "SX1", "3"}};
        for (String[] s : subjects) {
            Subject subject = new Subject();
            subject.setName(s[0]);
            subject.setCode(s[1]);
            subject.setSortNo(Integer.parseInt(s[2]));
            subjectMapper.insert(subject);
        }
        // 为「政治」加章节
        Subject politics = subjectMapper.selectOne(new LambdaQueryWrapper<Subject>().eq(Subject::getName, "政治"));
        if (politics == null) {
            return;
        }
        String[] chapters = {"马克思主义基本原理", "毛泽东思想和中国特色社会主义理论体系概论", "中国近现代史纲要"};
        for (int i = 0; i < chapters.length; i++) {
            Chapter chapter = new Chapter();
            chapter.setSubjectId(politics.getId());
            chapter.setName(chapters[i]);
            chapter.setSortNo(i + 1);
            chapterMapper.insert(chapter);
        }
        Chapter firstChapter = chapterMapper.selectOne(new LambdaQueryWrapper<Chapter>()
                .eq(Chapter::getSubjectId, politics.getId()).orderByAsc(Chapter::getSortNo).last("LIMIT 1"));
        if (firstChapter == null) {
            return;
        }
        seedSampleQuestion(politics.getId(), firstChapter.getId());
    }

    private void seedSampleQuestion(Long subjectId, Long chapterId) {
        // 单选题
        Question q1 = newQuestion(subjectId, chapterId, 1, 3,
                "马克思主义哲学认为，世界统一于什么？",
                "世界统一于物质，物质是不依赖于人的意识并能为人的意识所反映的客观实在。",
                null);
        questionMapper.insert(q1);
        insertOption(q1.getId(), "运动", 0, 0);
        insertOption(q1.getId(), "物质", 1, 1);
        insertOption(q1.getId(), "精神", 0, 2);
        insertOption(q1.getId(), "实践", 0, 3);

        // 多选题
        Question q2 = newQuestion(subjectId, chapterId, 2, 4,
                "下列属于唯物辩证法基本规律的有？",
                "对立统一规律、质量互变规律、否定之否定规律是唯物辩证法的三大基本规律。",
                null);
        questionMapper.insert(q2);
        insertOption(q2.getId(), "对立统一规律", 1, 0);
        insertOption(q2.getId(), "质量互变规律", 1, 1);
        insertOption(q2.getId(), "否定之否定规律", 1, 2);
        insertOption(q2.getId(), "价值规律", 0, 3);

        // 判断题
        Question q3 = newQuestion(subjectId, chapterId, 3, 2,
                "意识是物质世界长期发展的产物。",
                "意识是物质世界长期发展的产物，是人脑的机能和客观存在的主观映象。",
                "true");
        questionMapper.insert(q3);
    }

    private Question newQuestion(Long subjectId, Long chapterId, int type, int difficulty,
                                 String content, String analysis, String answer) {
        Question q = new Question();
        q.setSubjectId(subjectId);
        q.setChapterId(chapterId);
        q.setType(type);
        q.setDifficulty(difficulty);
        q.setContent(content);
        q.setAnalysis(analysis);
        q.setAnswer(answer);
        q.setYear(2024);
        return q;
    }

    private void insertOption(Long questionId, String content, int isCorrect, int sortNo) {
        Option option = new Option();
        option.setQuestionId(questionId);
        option.setContent(content);
        option.setIsCorrect(isCorrect);
        option.setSortNo(sortNo);
        optionMapper.insert(option);
    }
}
