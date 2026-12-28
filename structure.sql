create table activity
(
    id               int auto_increment comment '活动ID'
        primary key,
    clubId           int                                not null comment '社团ID',
    activityName     varchar(200)                       not null comment '活动名称',
    activityType     varchar(50)                        null comment '活动类型',
    description      varchar(1000)                      null comment '活动简介',
    startTime        datetime                           null comment '活动时间',
    endTime          datetime                           null comment '结束时间',
    location         varchar(200)                       null comment '活动地点',
    participantLimit int                                null comment '参与人数限制',
    posters          varchar(2000)                      null comment '活动海报（多个URL用逗号分隔，最多3张）',
    status           varchar(20)                        null comment '活动状态：草稿、待审核、已通过、已拒绝、进行中、已结束',
    rejectReason     varchar(500)                       null comment '拒绝原因',
    createTime       datetime default CURRENT_TIMESTAMP not null comment '创建时间'
)
    comment '活动表' charset = utf8mb4;

create table activity_participant
(
    id         int auto_increment comment '报名ID'
        primary key,
    activityId int                                   not null comment '活动ID',
    studentId  int                                   not null comment '学生ID',
    status     varchar(20) default '待审核'          not null comment '报名状态：待审核、已通过、已拒绝',
    applyTime  datetime    default CURRENT_TIMESTAMP not null comment '报名时间',
    reviewTime datetime                              null comment '审核时间',
    reviewerId int                                   null comment '审核人ID'
)
    comment '活动报名表' charset = utf8mb4;

create table announcement
(
    id          int auto_increment comment '公告ID'
        primary key,
    title       varchar(200)                          not null comment '公告标题',
    content     text                                  null comment '公告内容',
    images      varchar(2000)                         null comment '图片URL（多个URL用逗号分隔，最多5张）',
    publishTime datetime                              null comment '发布时间',
    publisherId int                                   null comment '发布人ID',
    status      varchar(20) default '草稿'            null comment '状态：草稿、已发布',
    createTime  datetime    default CURRENT_TIMESTAMP not null comment '创建时间'
)
    comment '公告表' charset = utf8mb4;

create table club
(
    id           int auto_increment comment '社团ID'
        primary key,
    clubName     varchar(100)                       not null comment '社团名称',
    categoryId   int                                null comment '分类ID',
    logo         varchar(500)                       null comment '社团logo地址',
    description  varchar(1000)                      null comment '社团简介',
    foundingTime date                               null comment '成立时间',
    presidentId  int                                null comment '社团长ID',
    status       varchar(20)                        null comment '社团状态：审核中、正常、暂停、注销',
    createTime   datetime default CURRENT_TIMESTAMP not null comment '创建时间'
)
    comment '社团表' charset = utf8mb4;

create table club_application
(
    id           int auto_increment comment '申请ID'
        primary key,
    clubId       int                                   not null comment '社团ID',
    studentId    int                                   not null comment '学生ID',
    status       varchar(20) default '待审核'          not null comment '申请状态：待审核、已通过、已拒绝',
    applyTime    datetime    default CURRENT_TIMESTAMP not null comment '申请时间',
    reviewTime   datetime                              null comment '审核时间',
    reviewerId   int                                   null comment '审核人ID',
    rejectReason varchar(500)                          null comment '拒绝原因'
)
    comment '社团申请表' charset = utf8mb4;

create table club_category
(
    id           int auto_increment comment '分类ID'
        primary key,
    categoryName varchar(50)                        not null comment '分类名称',
    description  varchar(500)                       null comment '分类描述',
    createTime   datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    constraint categoryName
        unique (categoryName)
)
    comment '社团分类表' charset = utf8mb4;

create table club_establishment_application
(
    id             int auto_increment comment '申请ID'
        primary key,
    studentId      int                                   not null comment '发起人ID',
    clubName       varchar(100)                          not null comment '社团名称',
    categoryId     int                                   null comment '社团分类ID',
    logo           varchar(500)                          null comment '社团logo地址',
    description    varchar(1000)                         null comment '社团简介',
    foundingTime   date                                  null comment '成立时间',
    presidentPhone varchar(20)                           null comment '社团长联系电话',
    purpose        varchar(1000)                         null comment '社团宗旨',
    constitution   varchar(2000)                         null comment '社团章程',
    founderInfo    varchar(500)                          null comment '发起人信息',
    advisorInfo    varchar(500)                          null comment '指导老师信息',
    activityPlan   varchar(1000)                         null comment '社团活动计划',
    status         varchar(20) default '审核中'          not null comment '申请状态：审核中、已通过、已拒绝',
    applyTime      datetime    default CURRENT_TIMESTAMP not null comment '申请时间',
    reviewTime     datetime                              null comment '审核时间',
    reviewerId     int                                   null comment '审核人ID',
    rejectReason   varchar(500)                          null comment '拒绝原因'
)
    comment '社团成立申请表' charset = utf8mb4;

create table club_member
(
    id        int auto_increment comment '成员ID'
        primary key,
    clubId    int                                null comment '社团ID',
    studentId int                                null comment '学生ID',
    joinTime  datetime default CURRENT_TIMESTAMP not null comment '加入时间'
)
    comment '社团成员表' charset = utf8mb4;

create table club_news
(
    id          int auto_increment comment '资讯ID'
        primary key,
    clubId      int                                   null comment '社团ID',
    title       varchar(200)                          not null comment '资讯标题',
    content     text                                  null comment '资讯内容',
    coverImage  varchar(500)                          null comment '封面图片URL',
    publishTime datetime                              null comment '发布时间',
    publisherId int                                   null comment '发布人ID',
    status      varchar(20) default '草稿'            null comment '状态：草稿、已发布',
    createTime  datetime    default CURRENT_TIMESTAMP not null comment '创建时间'
)
    comment '社团资讯表' charset = utf8mb4;

create table forum_favorite
(
    id         int auto_increment comment '收藏ID'
        primary key,
    postId     int                                not null comment '帖子ID',
    studentId  int                                not null comment '收藏人ID',
    createTime datetime default CURRENT_TIMESTAMP not null comment '收藏时间',
    constraint uk_post_student
        unique (postId, studentId) comment '同一用户对同一帖子只能收藏一次'
)
    comment '论坛收藏表' charset = utf8mb4;

create table forum_like
(
    id         int auto_increment comment '点赞ID'
        primary key,
    postId     int                                not null comment '帖子ID',
    studentId  int                                not null comment '点赞人ID',
    createTime datetime default CURRENT_TIMESTAMP not null comment '点赞时间',
    constraint uk_post_student
        unique (postId, studentId) comment '同一用户对同一帖子只能点赞一次'
)
    comment '论坛点赞表' charset = utf8mb4;

create table forum_post
(
    id         int auto_increment comment '帖子ID'
        primary key,
    clubId     int                                   not null comment '社团ID',
    studentId  int                                   not null comment '发布人ID',
    title      varchar(200)                          not null comment '帖子标题',
    content    text                                  null comment '帖子内容',
    viewCount  int         default 0                 null comment '浏览量',
    replyCount int         default 0                 null comment '回复数',
    likeCount  int         default 0                 null comment '点赞数',
    isTop      varchar(10) default '否'              null comment '是否置顶（是/否）',
    isEssence  varchar(10) default '否'              null comment '是否精华（是/否）',
    images     varchar(2000)                         null comment '图片URL（多个URL用逗号分隔，最多5张）',
    video      varchar(500)                          null comment '视频URL（最多1个，200MB以内）',
    createTime datetime    default CURRENT_TIMESTAMP not null comment '发布时间'
)
    comment '论坛帖子表' charset = utf8mb4;

create table forum_reply
(
    id         int auto_increment comment '回复ID'
        primary key,
    postId     int                                not null comment '帖子ID',
    studentId  int                                not null comment '回复人ID',
    content    text                               not null comment '回复内容',
    createTime datetime default CURRENT_TIMESTAMP not null comment '回复时间'
)
    comment '论坛回复表' charset = utf8mb4;

create table system_config
(
    id          int auto_increment comment '配置ID'
        primary key,
    configKey   varchar(100)                       not null comment '配置键',
    configValue text                               null comment '配置值',
    description varchar(500)                       null comment '配置描述',
    createTime  datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    constraint configKey
        unique (configKey)
)
    comment '系统配置表' charset = utf8mb4;

create table user
(
    id         int auto_increment comment '用户ID'
        primary key,
    username   varchar(50)                           not null comment '用户名',
    password   varchar(100)                          not null comment '密码',
    role       varchar(20)                           not null comment '角色：学生、社团长、管理员',
    createTime datetime    default CURRENT_TIMESTAMP not null comment '创建时间',
    realName   varchar(50)                           null comment '真实姓名',
    studentId  varchar(50)                           null comment '学号',
    className  varchar(50)                           null comment '班级',
    major      varchar(50)                           null comment '专业',
    phone      varchar(20)                           null comment '电话',
    email      varchar(50)                           null comment '邮箱',
    avatar     varchar(500)                          null comment '头像URL',
    bio        varchar(500)                          null comment '个人介绍',
    isDisabled varchar(10) default '否'              null comment '是否禁用（是/否）',
    constraint username
        unique (username)
)
    comment '用户表' charset = utf8mb4;

create table question_bank
(
    id           int auto_increment comment '题库ID'
        primary key,
    name         varchar(100)                       not null comment '题库名称',
    description  varchar(500)                       null comment '题库描述',
    createUserId int                                not null comment '创建人ID（关联user表）',
    createTime   datetime default CURRENT_TIMESTAMP null comment '创建时间',
    status       tinyint  default 1                 null comment '状态：0-禁用，1-启用',
    constraint question_bank_ibfk_1
        foreign key (createUserId) references user (id)
            on delete cascade
)
    comment '题库表' charset = utf8mb4;

create table answer_record
(
    id         int auto_increment comment '记录ID'
        primary key,
    userId     int               not null comment '学生ID',
    bankId     int               not null comment '题库ID',
    startTime  datetime          not null comment '开始答题时间',
    endTime    datetime          null comment '提交时间',
    totalScore int               null comment '总分',
    userScore  int               null comment '所得分数',
    status     tinyint default 0 null comment '状态：0-未提交，1-已提交',
    constraint answer_record_ibfk_1
        foreign key (userId) references user (id)
            on delete cascade,
    constraint answer_record_ibfk_2
        foreign key (bankId) references question_bank (id)
            on delete cascade
)
    comment '答题记录表（主记录）' charset = utf8mb4;

create index bankId
    on answer_record (bankId);

create index userId
    on answer_record (userId);

create table question
(
    id         int auto_increment
        primary key,
    bankId     int                                not null comment '所属题库ID',
    type       tinyint                            not null comment '题型：1-单选，2-多选，3-判断',
    content    text                               not null comment '题目内容',
    options    json                               null comment '选项（JSON数组，如["A.选项1","B.选项2"]）',
    answer     varchar(200)                       not null comment '正确答案（单选存字母，多选用逗号分隔，判断存"T"/"F"）',
    score      int      default 1                 not null comment '分值',
    createTime datetime default CURRENT_TIMESTAMP null comment '创建时间',
    constraint question_ibfk_1
        foreign key (bankId) references question_bank (id)
            on delete cascade
)
    comment '题目表' charset = utf8mb4;

create table answer_detail
(
    id         int auto_increment comment '详情ID'
        primary key,
    recordId   int               not null comment '答题记录ID',
    questionId int               not null comment '题目ID',
    userAnswer varchar(200)      null comment '用户答案（单选/判断存字母，多选用逗号分隔）',
    isCorrect  tinyint default 0 null comment '是否正确：0-错误，1-正确',
    score      int               null comment '本题得分',
    constraint answer_detail_ibfk_1
        foreign key (recordId) references answer_record (id)
            on delete cascade,
    constraint answer_detail_ibfk_2
        foreign key (questionId) references question (id)
            on delete cascade
)
    comment '答题详情表' charset = utf8mb4;

create index questionId
    on answer_detail (questionId);

create index recordId
    on answer_detail (recordId);

create index bankId
    on question (bankId);

create index createUserId
    on question_bank (createUserId);

