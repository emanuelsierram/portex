ALTER TABLE mi_antorcha.niveles_antorcha
    ADD COLUMN descripcion VARCHAR(150) NOT NULL DEFAULT '';

ALTER TABLE mi_antorcha.niveles_antorcha
    ADD COLUMN icono VARCHAR(500) NOT NULL DEFAULT 'https://raw.githubusercontent.com/emanuelsierram/portex-resources/4e50d00c46385710ce74ab44ac19383f9b31260e/assets/images/icons/antorcha-logo.svg';

UPDATE mi_antorcha.niveles_antorcha
SET descripcion = CASE nivel
    WHEN 0 THEN 'Oscuridad'
    WHEN 1 THEN 'Antorcha inicial'
    WHEN 2 THEN 'Antorcha en preparación'
    WHEN 3 THEN 'Luz inicial'
    WHEN 4 THEN 'Luz en crecimiento'
    WHEN 5 THEN 'Misionero en formación'
    WHEN 6 THEN 'Misionero comprometido'
    WHEN 7 THEN 'Misionero constante'
    WHEN 8 THEN 'Misionero dedicado'
    WHEN 9 THEN 'Misionero profesional'
    WHEN 10 THEN 'Misionero Excelente'
END
WHERE nivel BETWEEN 0 AND 10;
