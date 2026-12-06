DROP DATABASE IF EXISTS aahw_nevada;
CREATE DATABASE IF NOT EXISTS aahw_nevada CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE aahw_nevada;

CREATE TABLE tipo_mercenario (
                                 id_tipo     INT         NOT NULL,
                                 descripcion VARCHAR(30) NOT NULL,
                                 CONSTRAINT pk_tipo_mercenario PRIMARY KEY (id_tipo),
                                 CONSTRAINT uq_tipo_mercenario_descripcion UNIQUE (descripcion)
); -- 1: Agente Tactico | 2: Unidad ATP

CREATE TABLE mercenario (
                            id                   INT         NOT NULL AUTO_INCREMENT,
                            id_tipo              INT         NOT NULL,
                            alias                VARCHAR(60) NOT NULL,
                            sector_despliegue    VARCHAR(50) NOT NULL,
                            nivel_peligro        INT         NOT NULL,
                            especialidad         VARCHAR(30) NULL,      -- Solo AgenteTactico
                            misiones_completadas INT         NULL,      -- Solo AgenteTactico
                            nivel_implante       INT         NULL,      -- Solo UnidadATP
                            implante_activo      BOOLEAN     NULL,      -- Solo UnidadATP
                            CONSTRAINT pk_mercenario PRIMARY KEY (id),
                            CONSTRAINT fk_mercenario_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_mercenario (id_tipo),
                            CONSTRAINT ck_mercenario_peligro CHECK (nivel_peligro BETWEEN 1 AND 10),
                            CONSTRAINT ck_mercenario_especialidad CHECK (especialidad IN ('Infiltracion', 'Asalto', 'Francotirador'))
);

-- Datos iniciales
INSERT INTO tipo_mercenario (id_tipo, descripcion) VALUES (1, 'Agente Tactico');
INSERT INTO tipo_mercenario (id_tipo, descripcion) VALUES (2, 'Unidad ATP');