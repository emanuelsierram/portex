package com.portex.miantorcha.dominio.modelo.entidad;

import lombok.Getter;

import java.time.LocalDate;

import static com.portex.compartido.dominio.ValidadorArgumento.validarObligatorio;

@Getter
public class Evento {

    private Long id;
    private String urlBanner;
    private String urlActividad;
    private Long idTipoActividad;
    private LocalDate fechaRealizacion;
    private String descripcionOtro;

    public Evento(Long id, String urlBanner, String urlActividad, Long idTipoActividad,
                  LocalDate fechaRealizacion, String descripcionOtro) {
        validarObligatorio(urlBanner, "La URL del banner es obligatoria");
        validarObligatorio(urlActividad, "La URL de la actividad es obligatoria");
        validarObligatorio(idTipoActividad, "El tipo de actividad es obligatorio");
        validarObligatorio(fechaRealizacion, "La fecha de realización es obligatoria");
        if (urlBanner.trim().isEmpty()) {
            throw new IllegalArgumentException("La URL del banner es obligatoria");
        }
        if (urlActividad.trim().isEmpty()) {
            throw new IllegalArgumentException("La URL de la actividad es obligatoria");
        }

        this.id = id;
        this.urlBanner = urlBanner;
        this.urlActividad = urlActividad;
        this.idTipoActividad = idTipoActividad;
        this.fechaRealizacion = fechaRealizacion;
        this.descripcionOtro = descripcionOtro;
    }
}
