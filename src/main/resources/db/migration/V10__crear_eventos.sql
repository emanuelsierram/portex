CREATE TABLE mi_antorcha.eventos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    url_banner VARCHAR(1000) NOT NULL,
    url_actividad VARCHAR(1000) NOT NULL,
    id_tipo_actividad BIGINT NOT NULL,
    fecha_realizacion DATE NOT NULL,
    descripcion_otro VARCHAR(250) NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_evento_tipo_actividad
        FOREIGN KEY (id_tipo_actividad) REFERENCES mi_antorcha.tipos_actividad(id)
);
