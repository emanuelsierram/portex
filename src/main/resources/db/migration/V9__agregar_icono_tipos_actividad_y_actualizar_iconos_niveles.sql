ALTER TABLE mi_antorcha.tipos_actividad
    ADD COLUMN icono VARCHAR(500) NOT NULL DEFAULT 'https://raw.githubusercontent.com/emanuelsierram/portex-resources/4e50d00c46385710ce74ab44ac19383f9b31260e/assets/images/icons/tp-actividad-1.svg';

ALTER TABLE mi_antorcha.niveles_antorcha
    ALTER COLUMN icono SET DEFAULT 'https://raw.githubusercontent.com/emanuelsierram/portex-resources/4e50d00c46385710ce74ab44ac19383f9b31260e/assets/images/icons/antorcha-logo.svg';

UPDATE mi_antorcha.niveles_antorcha
SET icono = 'https://raw.githubusercontent.com/emanuelsierram/portex-resources/4e50d00c46385710ce74ab44ac19383f9b31260e/assets/images/icons/antorcha-logo.svg';
