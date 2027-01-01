package com.portex.miantorcha.dominio.modelo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class DtoEvento {

    private Long id;
    private String urlBanner;
    private String urlActividad;
    private Long idTipoActividad;
    private LocalDate fechaRealizacion;
    private String descripcionOtro;
}
