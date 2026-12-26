CREATE TABLE `file_entries`
(
    `id`            int(11)     NOT NULL AUTO_INCREMENT,
    `shard_md5`     varchar(50) NOT NULL,
    `file_name`     text                 DEFAULT NULL,
    `file_size`     int(11)              DEFAULT NULL,
    `directory_id`  varchar(50) NOT NULL,
    `create_time`   datetime             DEFAULT NULL,
    `file_manifest` text        NOT NULL,
    `banned`        int(11)     NOT NULL DEFAULT 0 COMMENT '0 | 1, 1 means banned',
    `banned_reason` text        NOT NULL,
    `access_count`  int(11)     NOT NULL DEFAULT 0,
    `update_time`   datetime             DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `file_entries_UN` (`directory_id`,`shard_md5`),
    FULLTEXT KEY `ft_file_name` (`file_name`
        )
) ENGINE = InnoDB
  AUTO_INCREMENT = 25748
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;

CREATE TABLE `schedule_log`
(
    `id`          int(11)     NOT NULL AUTO_INCREMENT,
    `type`        varchar(50) NOT NULL,
    `affect_id`   int(11)     NOT NULL,
    `state`       varchar(10) NOT NULL,
    `message`     text                 DEFAULT NULL,
    `exception`   text                 DEFAULT NULL,
    `create_time` datetime    NOT NULL DEFAULT current_timestamp() COMMENT 'create time',
    `update_time` datetime    NOT NULL COMMENT 'last update time',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2954 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='scheduled tasks execute logs';

CREATE TABLE `song_data`
(
    `id`              int(11)     NOT NULL AUTO_INCREMENT,
    `md5`             text        NOT NULL,
    `sha256`          text        NOT NULL,
    `entry_id`        int(11)     NOT NULL,
    `title`           text        NOT NULL,
    `sub_title`       text        NOT NULL,
    `artist`          text        NOT NULL,
    `sub_artist`      text        NOT NULL,
    `miss_flag`       varchar(1)           DEFAULT NULL,
    `file_name`       text                 DEFAULT NULL,
    `genre`           text        NOT NULL,
    `back_bmp`        text        NOT NULL,
    `bpm`             double      NOT NULL,
    `min_bpm`         double      NOT NULL,
    `judge_rank`      int(11)     NOT NULL,
    `judge_rank_type` varchar(20) NOT NULL,
    `mode`            varchar(25) NOT NULL,
    `play_level`      text                 DEFAULT NULL,
    `player`          int(11)     NOT NULL,
    `preview`         text                 DEFAULT NULL,
    `stage_file`      text        NOT NULL,
    `total`           double      NOT NULL,
    `total_type`      varchar(10) NOT NULL,
    `length`          int(11)     NOT NULL,
    `banner`          text        NOT NULL,
    `max_bpm`         double      NOT NULL,
    `notes`           int(11)     NOT NULL DEFAULT 0,
    `difficulty`      int(11)     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `song_data_sha256_IDX` (`sha256`(768)) USING BTREE,
    UNIQUE KEY `md5_UN` (`md5`) USING HASH,
    KEY `song_data_entry_id_IDX` (`entry_id`
        ) USING BTREE,
    FULLTEXT KEY `ft_title` (`title`),
  FULLTEXT KEY `ft_sub_title` (`sub_title`),
  FULLTEXT KEY `ft_artist` (`artist`),
  FULLTEXT KEY `ft_sub_artist` (`sub_artist`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 266054
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;

CREATE TABLE `table_category`
(
    `id`          int(11)     NOT NULL AUTO_INCREMENT,
    `name`        varchar(25) NOT NULL,
    `order_index` int(11) DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='table category';

CREATE TABLE `table_data`
(
    `id`        int(11)     NOT NULL AUTO_INCREMENT,
    `header_id` int(11)     NOT NULL,
    `artist`    text        NOT NULL,
    `level` varchar(128) NOT NULL,
    `url`       text        NOT NULL,
    `sha256`    text        NOT NULL,
    `md5`       text        NOT NULL,
    `title`     text        NOT NULL,
    `comment`   text        NOT NULL,
    `url_diff`  text        NOT NULL,
    `song_id`   int(11) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY         `table_data_song_id_IDX`(`song_id`
) USING BTREE,
  KEY `table_data_header_id_IDX` (`header_id`) USING BTREE,
  KEY `table_data_md5_IDX` (`md5`(768)) USING BTREE,
  KEY `table_data_sha256_IDX` (`sha256`(768)) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=45642 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `table_header`
(
    `id`            int(11)      NOT NULL AUTO_INCREMENT,
    `header_url` varchar(128) NOT NULL,
    `data_url`   varchar(128) NOT NULL,
    `name`          varchar(60)  NOT NULL,
    `original_url`  varchar(60)  NOT NULL,
    `symbol`        varchar(10)  NOT NULL,
    `level_orders`  varchar(128) NOT NULL,
    `data_count`    int(11)     DEFAULT 0,
    `missing_count` int(11)     DEFAULT 0,
    `type`          varchar(10) DEFAULT 'TABLE' COMMENT '"TABLE" | "EVENT"',
    `selfhost_flag` int(11)     DEFAULT 0,
    `category_id`   int(11)     DEFAULT -1,
    `tag_id` int(11) DEFAULT -1,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=54 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ginger_rush.table_missing_data definition

CREATE TABLE `table_missing_data`
(
    `id`            int(11) NOT NULL AUTO_INCREMENT,
    `url`           text         DEFAULT NULL,
    `url_diff`      text         DEFAULT NULL,
    `title`         text         DEFAULT NULL,
    `level`         varchar(128) DEFAULT NULL,
    `artist`        text         DEFAULT NULL,
    `sha256`        text    NOT NULL,
    `md5`           text    NOT NULL,
    `comment`       text    NOT NULL,
    `header_name`   varchar(60)  DEFAULT NULL,
    `header_symbol` varchar(10)  DEFAULT NULL,
    `header_id`     int(11)      DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 99366
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;

CREATE TABLE `color_tags`
(
    `id`             int(11)      NOT NULL AUTO_INCREMENT,
    `tag_name`       varchar(128) NOT NULL,
    `tag_color`      varchar(10)  NOT NULL,
    `tag_text_color` varchar(10)  NOT NULL,
    `tag_comment`    varchar(128) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `file_logs`
(
    `id`          int(11)     NOT NULL AUTO_INCREMENT,
    `type`        varchar(15) NOT NULL COMMENT 'UPLOAD | DELETE',
    `file_name`   text        NOT NULL,
    `file_size`   int(11)     NOT NULL,
    `create_time` datetime    NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `reconcile_runs`
(
    `id`           int(11)      NOT NULL AUTO_INCREMENT,
    `start_at`     datetime     NOT NULL,
    `end_at`       datetime   DEFAULT NULL,
    `result`       varchar(1) DEFAULT NULL COMMENT 'O | X',
    `message`      text       DEFAULT NULL,
    `elapsed_time` int(11)    DEFAULT NULL,
    `type`         varchar(50)  NOT NULL,
    `trigger_by`   varchar(128) NOT NULL COMMENT '"SCHEDULE" | ...',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ginger_rush.file_pendings definition
CREATE TABLE `file_pendings`
(
    `id`               int(11)     NOT NULL AUTO_INCREMENT,
    `entry_id`         int(11)              DEFAULT NULL,
    `file_manifest`    text        NOT NULL,
    `diff_song`        mediumtext  NOT NULL,
    `status`           varchar(15) NOT NULL DEFAULT 'AWAIT',
    `create_time`      datetime    NOT NULL,
    `shard_md5`        varchar(50) NOT NULL,
    `file_name`        text        NOT NULL,
    `type`             varchar(10) NOT NULL,
    `active_shard_md5` varchar(50) GENERATED ALWAYS AS (if(`status` = 'AWAIT', `shard_md5`, NULL)) STORED,
    `active_entry_id`  int(11) GENERATED ALWAYS AS (if(`status` = 'AWAIT', `entry_id`, NULL)) STORED,
    `public_id`        char(8)     NOT NULL,
    `banner_name`      text        NOT NULL,
    `backbmp_name`     text        NOT NULL,
    `stagefile_name`   text        NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uq_active_shard_md5` (`active_shard_md5`),
    UNIQUE KEY `uq_active_entry_id` (`active_entry_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;

-- ginger_rush.resource_files definition
CREATE TABLE `resource_files`
(
    `id`                int(11)      NOT NULL AUTO_INCREMENT,
    `file_name`         text         NOT NULL,
    `file_size`         bigint(20)   NOT NULL,
    `resource_category` varchar(50)  NOT NULL,
    `resource_type`     varchar(50)  NOT NULL,
    `directory_id`      varchar(128) NOT NULL,
    `sha256`            varchar(128) NOT NULL,
    `md5`               varchar(128) NOT NULL,
    `create_time`       datetime     NOT NULL,
    `update_time`       datetime              DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;

-- ginger_rush.resource_pendings definition
CREATE TABLE `resource_pendings`
(
    `id`                   int(11)      NOT NULL AUTO_INCREMENT,
    `resource_id`          int(11)               DEFAULT NULL,
    `type`                 varchar(15)  NOT NULL,
    `file_name`            varchar(255) NOT NULL,
    `file_size`            bigint(20)   NOT NULL,
    `resource_category`    varchar(50)  NOT NULL,
    `resource_type`        varchar(50)  NOT NULL,
    `directory_id`         varchar(128) NOT NULL,
    `sha256`               varchar(128) NOT NULL,
    `md5`                  varchar(128) NOT NULL,
    `public_id`            char(8)      NOT NULL,
    `status`               varchar(15)  NOT NULL DEFAULT 'AWAIT',
    `create_time`          datetime     NOT NULL,
    `active_resource_id`   int(11) GENERATED ALWAYS AS (if(`status` = 'AWAIT', `resource_id`, NULL)) STORED,
    `active_resource_key`  varchar(512) GENERATED ALWAYS AS (if(`status` = 'AWAIT', concat(`resource_category`, '/', `resource_type`, '/', `file_name`), NULL)) STORED,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uq_active_resource_id` (`active_resource_id`),
    UNIQUE KEY `uq_active_resource_key` (`active_resource_key`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;

-- ginger_rush.event_log definition
CREATE TABLE `event_log`
(
    `id`          int(11)      NOT NULL AUTO_INCREMENT,
    `event_type`  varchar(60)  NOT NULL,
    `payload`     text         NOT NULL,
    `create_time` datetime     NOT NULL DEFAULT current_timestamp() COMMENT 'create time',
    `create_user` varchar(128) NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;

-- ginger_rush.dict_type definition
CREATE TABLE `dict_type`
(
    `id`          int(11)      NOT NULL AUTO_INCREMENT,
    `code`        varchar(128) NOT NULL,
    `name`        varchar(128) NOT NULL,
    `status`      int(11)      NOT NULL DEFAULT 0,
    `create_time` datetime     NOT NULL DEFAULT current_timestamp() COMMENT 'create time',
    `update_time` datetime              DEFAULT NULL COMMENT 'last update time',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;

-- ginger_rush.dict_data definition
CREATE TABLE `dict_data`
(
    `id`          int(11)      NOT NULL AUTO_INCREMENT,
    `type_id`     int(11)      NOT NULL,
    `value`       varchar(128) NOT NULL,
    `desc`        text         NOT NULL,
    `order`       varchar(128) NOT NULL,
    `create_time` datetime     NOT NULL DEFAULT current_timestamp() COMMENT 'create time',
    `update_time` datetime              DEFAULT NULL COMMENT 'last update time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `dict_data_unique` (`value`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;