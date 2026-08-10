-- ============================================================
-- 考研辅助学习平台 数据库 DDL
-- 数据库：kaoyan_max  字符集：utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS kaoyan_max DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE kaoyan_max;

-- ---------------------------- 用户与权限 ----------------------------
DROP TABLE IF EXISTS tb_user;
CREATE TABLE tb_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    nickname    VARCHAR(50)           COMMENT '昵称',
    email       VARCHAR(50)           COMMENT '邮箱',
    phone       VARCHAR(20)           COMMENT '手机号',
    avatar      VARCHAR(255)          COMMENT '头像',
    gender      TINYINT      NOT NULL DEFAULT 0 COMMENT '0=未知 1=男 2=女',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0=正常 1=禁用',
    points      INT          NOT NULL DEFAULT 0 COMMENT '积分',
    intro       VARCHAR(255)          COMMENT '简介',
    create_time DATETIME              COMMENT '创建时间',
    update_time DATETIME              COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

DROP TABLE IF EXISTS tb_role;
CREATE TABLE tb_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(50)  NOT NULL COMMENT '角色编码',
    name        VARCHAR(50)  NOT NULL COMMENT '角色名称',
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

DROP TABLE IF EXISTS tb_user_role;
CREATE TABLE tb_user_role (
    id      BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ---------------------------- 题库 ----------------------------
DROP TABLE IF EXISTS tb_subject;
CREATE TABLE tb_subject (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL COMMENT '科目名',
    code        VARCHAR(20)          COMMENT '科目编码',
    sort_no     INT         NOT NULL DEFAULT 0,
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科目表';

DROP TABLE IF EXISTS tb_chapter;
CREATE TABLE tb_chapter (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    subject_id  BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    sort_no     INT          NOT NULL DEFAULT 0,
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_chapter_subject (subject_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='章节表';

DROP TABLE IF EXISTS tb_question;
CREATE TABLE tb_question (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    subject_id  BIGINT   NOT NULL,
    chapter_id  BIGINT            COMMENT '可空=综合题',
    type        TINYINT  NOT NULL COMMENT '1单选2多选3判断4简答',
    difficulty  TINYINT  NOT NULL DEFAULT 3 COMMENT '1~5',
    content     TEXT     NOT NULL COMMENT '题干',
    analysis    TEXT              COMMENT '解析',
    answer      VARCHAR(500)      COMMENT '判断/简答参考答案',
    year        INT               COMMENT '年份标签',
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_question_subject (subject_id),
    KEY idx_question_chapter (chapter_id),
    KEY idx_question_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

DROP TABLE IF EXISTS tb_option;
CREATE TABLE tb_option (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    question_id BIGINT       NOT NULL,
    content     VARCHAR(500) NOT NULL,
    is_correct  TINYINT      NOT NULL DEFAULT 0 COMMENT '0错1对',
    sort_no     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_option_question (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选项表';

DROP TABLE IF EXISTS tb_answer_record;
CREATE TABLE tb_answer_record (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL,
    question_id BIGINT      NOT NULL,
    user_answer VARCHAR(500)         COMMENT '用户作答',
    is_correct  TINYINT              COMMENT '0错1对',
    answer_time DATETIME    NOT NULL,
    create_time DATETIME,
    PRIMARY KEY (id),
    KEY idx_record_user (user_id),
    KEY idx_record_user_time (user_id, answer_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题记录表';

DROP TABLE IF EXISTS tb_wrong_question;
CREATE TABLE tb_wrong_question (
    id               BIGINT   NOT NULL AUTO_INCREMENT,
    user_id          BIGINT   NOT NULL,
    question_id      BIGINT   NOT NULL,
    wrong_count      INT      NOT NULL DEFAULT 1,
    last_wrong_time  DATETIME NOT NULL,
    status           TINYINT  NOT NULL DEFAULT 0 COMMENT '0在错题本1已掌握',
    create_time      DATETIME,
    update_time      DATETIME,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_question (user_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='错题本表';

DROP TABLE IF EXISTS tb_favorite_question;
CREATE TABLE tb_favorite_question (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id     BIGINT   NOT NULL,
    question_id BIGINT   NOT NULL,
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_fav_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目收藏表';

-- ---------------------------- 模拟考试 ----------------------------
DROP TABLE IF EXISTS tb_exam_paper;
CREATE TABLE tb_exam_paper (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    title        VARCHAR(100) NOT NULL,
    subject_id   BIGINT       NOT NULL,
    total_score  INT          NOT NULL DEFAULT 0,
    pass_score   INT          NOT NULL DEFAULT 0,
    duration_min INT          NOT NULL COMMENT '考试时长(分钟)',
    type         TINYINT      NOT NULL DEFAULT 1 COMMENT '1手动2随机',
    status       TINYINT      NOT NULL DEFAULT 0 COMMENT '0未发布1已发布',
    create_time  DATETIME,
    update_time  DATETIME,
    deleted      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷表';

DROP TABLE IF EXISTS tb_exam_question;
CREATE TABLE tb_exam_question (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    paper_id    BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    score       INT    NOT NULL,
    sort_no     INT    NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_eq_paper (paper_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷题目关联表';

DROP TABLE IF EXISTS tb_exam_record;
CREATE TABLE tb_exam_record (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    paper_id    BIGINT   NOT NULL,
    user_id     BIGINT   NOT NULL,
    start_time  DATETIME NOT NULL,
    submit_time DATETIME          COMMENT '交卷时间',
    status      TINYINT  NOT NULL DEFAULT 0 COMMENT '0进行中1已交卷2已评分',
    score       INT      NOT NULL DEFAULT 0,
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_er_paper (paper_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

DROP TABLE IF EXISTS tb_exam_answer;
CREATE TABLE tb_exam_answer (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    record_id   BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    user_answer VARCHAR(500),
    is_correct  TINYINT,
    score       INT    NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_ea_record (record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试作答明细表';

-- ---------------------------- 学习计划 ----------------------------
DROP TABLE IF EXISTS tb_plan;
CREATE TABLE tb_plan (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL,
    title       VARCHAR(100) NOT NULL,
    subject_id  BIGINT,
    target      VARCHAR(255),
    start_date  DATE,
    end_date    DATE,
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0进行中1完成2放弃',
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_plan_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习计划表';

DROP TABLE IF EXISTS tb_plan_task;
CREATE TABLE tb_plan_task (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    plan_id     BIGINT       NOT NULL,
    title       VARCHAR(100) NOT NULL,
    task_date   DATE,
    duration    INT          COMMENT '预计时长(分钟)',
    done        TINYINT      NOT NULL DEFAULT 0,
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_pt_plan (plan_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计划每日任务表';

DROP TABLE IF EXISTS tb_check_in;
CREATE TABLE tb_check_in (
    id             BIGINT   NOT NULL AUTO_INCREMENT,
    user_id        BIGINT   NOT NULL,
    plan_id        BIGINT,
    check_date     DATE     NOT NULL,
    study_duration INT      COMMENT '学习时长(分钟)',
    memo           VARCHAR(255),
    create_time    DATETIME,
    update_time    DATETIME,
    deleted        TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_ci_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日打卡表';

-- ---------------------------- 院校 ----------------------------
DROP TABLE IF EXISTS tb_school;
CREATE TABLE tb_school (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    logo        VARCHAR(255),
    province    VARCHAR(50),
    city        VARCHAR(50),
    level       TINYINT      NOT NULL DEFAULT 0 COMMENT '0普通1=9852=2113=985且211',
    type        VARCHAR(50)           COMMENT '综合/理工/师范',
    intro       TEXT,
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='院校表';

DROP TABLE IF EXISTS tb_major;
CREATE TABLE tb_major (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    school_id   BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    code        VARCHAR(50),
    direction   VARCHAR(100),
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_major_school (school_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业表';

DROP TABLE IF EXISTS tb_score_line;
CREATE TABLE tb_score_line (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    school_id   BIGINT      NOT NULL,
    major_id    BIGINT,
    year        INT,
    score       INT,
    subject     VARCHAR(50)         COMMENT '考试科目',
    total       INT                 COMMENT '录取人数',
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_sl_school (school_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='历年分数线表';

DROP TABLE IF EXISTS tb_favorite_school;
CREATE TABLE tb_favorite_school (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id     BIGINT   NOT NULL,
    school_id   BIGINT   NOT NULL,
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_fs_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='院校收藏表';

-- ---------------------------- 社区 ----------------------------
DROP TABLE IF EXISTS tb_post;
CREATE TABLE tb_post (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    user_id        BIGINT       NOT NULL,
    title          VARCHAR(150) NOT NULL,
    content        TEXT         NOT NULL,
    tags           VARCHAR(255),
    view_count     INT          NOT NULL DEFAULT 0,
    like_count     INT          NOT NULL DEFAULT 0,
    comment_count  INT          NOT NULL DEFAULT 0,
    favorite_count INT          NOT NULL DEFAULT 0,
    status         TINYINT      NOT NULL DEFAULT 0 COMMENT '0正常1锁定2隐藏',
    top            TINYINT      NOT NULL DEFAULT 0,
    create_time    DATETIME,
    update_time    DATETIME,
    deleted        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_post_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区帖子表';

DROP TABLE IF EXISTS tb_comment;
CREATE TABLE tb_comment (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    post_id     BIGINT       NOT NULL,
    user_id     BIGINT       NOT NULL,
    parent_id   BIGINT       NOT NULL DEFAULT 0,
    content     VARCHAR(500) NOT NULL,
    like_count  INT          NOT NULL DEFAULT 0,
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_comment_post (post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子评论表';

DROP TABLE IF EXISTS tb_post_like;
CREATE TABLE tb_post_like (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    post_id     BIGINT   NOT NULL,
    user_id     BIGINT   NOT NULL,
    create_time DATETIME,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pl (post_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞表';

DROP TABLE IF EXISTS tb_post_favorite;
CREATE TABLE tb_post_favorite (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id     BIGINT   NOT NULL,
    post_id     BIGINT   NOT NULL,
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_pf_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子收藏表';

-- ---------------------------- 资料 ----------------------------
DROP TABLE IF EXISTS tb_material;
CREATE TABLE tb_material (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    user_id          BIGINT       NOT NULL,
    title            VARCHAR(150) NOT NULL,
    description      VARCHAR(500),
    category         VARCHAR(50)  NOT NULL COMMENT '真题/笔记/视频/其他',
    file_path        VARCHAR(255) NOT NULL COMMENT 'MinIO objectName',
    file_name        VARCHAR(255),
    file_size        BIGINT,
    file_type        VARCHAR(20),
    download_points  INT          NOT NULL DEFAULT 0,
    download_count   INT          NOT NULL DEFAULT 0,
    score            INT          NOT NULL DEFAULT 0 COMMENT '平均分*10',
    status           TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审核1通过2驳回',
    create_time      DATETIME,
    update_time      DATETIME,
    deleted          TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_material_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资料表';

DROP TABLE IF EXISTS tb_material_favorite;
CREATE TABLE tb_material_favorite (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id     BIGINT   NOT NULL,
    material_id BIGINT   NOT NULL,
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_mf_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资料收藏表';

DROP TABLE IF EXISTS tb_material_comment;
CREATE TABLE tb_material_comment (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    material_id BIGINT       NOT NULL,
    user_id     BIGINT       NOT NULL,
    content     VARCHAR(500) NOT NULL,
    rating      INT          COMMENT '1~5',
    create_time DATETIME,
    update_time DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_mc_material (material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资料评论表';
