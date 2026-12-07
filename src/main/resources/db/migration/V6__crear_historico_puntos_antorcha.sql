CREATE TABLE mi_antorcha.historial_puntos_antorcha (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_antorcha BIGINT NOT NULL,
    tipo_evento VARCHAR(40) NOT NULL,
    referencia VARCHAR(100) NOT NULL,
    puntos_ganados_acumulados INT NOT NULL,
    puntos_perdidos_acumulados INT NOT NULL,
    puntos_disponibles INT NOT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_historial_puntos_antorcha
        FOREIGN KEY (id_antorcha) REFERENCES mi_antorcha.antorcha(id),
    CONSTRAINT uq_historial_puntos_evento
        UNIQUE (id_antorcha, tipo_evento, referencia),
    CONSTRAINT chk_historial_puntos_ganados CHECK (puntos_ganados_acumulados >= 0),
    CONSTRAINT chk_historial_puntos_perdidos CHECK (puntos_perdidos_acumulados >= 0),
    CONSTRAINT chk_historial_puntos_disponibles CHECK (puntos_disponibles >= 0)
);

INSERT INTO mi_antorcha.historial_puntos_antorcha (
    id_antorcha,
    tipo_evento,
    referencia,
    puntos_ganados_acumulados,
    puntos_perdidos_acumulados,
    puntos_disponibles
)
SELECT antorcha.id,
       'MIGRACION_HISTORICA',
       'V6',
       COALESCE(SUM(CASE WHEN actividad.estado = 'HECHO' THEN actividad.puntos ELSE 0 END), 0),
       0,
       COALESCE(SUM(CASE WHEN actividad.estado = 'HECHO' THEN actividad.puntos ELSE 0 END), 0)
FROM mi_antorcha.antorcha antorcha
LEFT JOIN mi_antorcha.actividades actividad ON actividad.id_usuario = antorcha.id_usuario
GROUP BY antorcha.id;
