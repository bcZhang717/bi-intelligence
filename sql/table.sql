-- 用户表
create table user
(
    id            bigint auto_increment primary key comment 'id',

    user_account  varchar(256)                           not null comment '账号',
    user_password varchar(512)                           not null comment '密码',
    username      varchar(256)                           null comment '用户名',
    user_avatar   varchar(1024)                          null comment '头像',
    user_role     varchar(256) default 'user'            not null comment '用户角色: admin/user',
    create_time   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete     tinyint      default 0                 not null comment '是否删除: 0-删除, 1-未删除'
) comment '用户表';

create index idx_account on user (user_account);

-- 图表信息表
create table chart
(
    id              bigint auto_increment primary key comment 'id',
    name            varchar(128)                           null comment '图表名称',
    goal            text                                   null comment '分析目标',
    chart_data      text                                   null comment '图表数据',
    chart_type      varchar(128)                           null comment '图表类型',
    generate_chart  text                                   null comment '生成的图表数据',
    generate_result text                                   null comment '生成的分析结论',
    status          varchar(128) default 'wait'            not null comment '任务状态: wait/running/succeed/failed',
    execute_message text                                   null comment '任务执行信息',
    user_id         bigint                                 null comment '创建用户 id',
    create_time     datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time     datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete       tinyint      default 0                 not null comment '是否删除'
) comment '图表信息表';
