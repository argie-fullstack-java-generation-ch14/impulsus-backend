-- Esquema completo para Impulsus
CREATE DATABASE IF NOT EXISTS impulsus;

USE impulsus;

-- Tabla users
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100)  NOT NULL,
    email      VARCHAR(150)  NOT NULL UNIQUE,
    password   VARCHAR(255)  NOT NULL,
    role       VARCHAR(20)   NOT NULL,
    src        VARCHAR(500)  NULL,
    created_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabla tasks
CREATE TABLE IF NOT EXISTS tasks (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(150)  NOT NULL,
    description VARCHAR(1000),
    status      VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    user_id     BIGINT        NULL,
    due_date    DATE          NULL,
    category    VARCHAR(100)  NULL,
    tags        JSON          NULL,
    created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_tasks_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_tasks_user_id (user_id)
);

-- Permite reasignar o quitar el responsable de una tarea existente
ALTER TABLE tasks MODIFY COLUMN user_id BIGINT NULL;

-- Tabla task_comments
CREATE TABLE IF NOT EXISTS task_comments (
    id          VARCHAR(100) PRIMARY KEY,
    task_id     BIGINT       NOT NULL,
    text        TEXT         NOT NULL,
    author_name VARCHAR(100),
    author_src  VARCHAR(500),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NULL,
    CONSTRAINT fk_task_comments_task FOREIGN KEY (task_id) REFERENCES tasks(id),
    INDEX idx_task_comments_task_id (task_id)
);
