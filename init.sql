CREATE TABLE `user_points`
(
    `user_id`    varchar(255) NOT NULL DEFAULT '',
    `amount`     bigint       NOT NULL DEFAULT '0',
    `created_at` bigint       NOT NULL DEFAULT '0',
    `updated_at` bigint       NOT NULL DEFAULT '0',
    PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `user_point_history`
(
    `id`         bigint        NOT NULL AUTO_INCREMENT,
    `user_id`    varchar(255)  NOT NULL DEFAULT '',
    `amount`     bigint        NOT NULL DEFAULT '0',
    `reason`     varchar(1000) NOT NULL DEFAULT '',
    `created_at` bigint        NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`),
    KEY          `user` (`user_id`,`created_at` DESC) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;