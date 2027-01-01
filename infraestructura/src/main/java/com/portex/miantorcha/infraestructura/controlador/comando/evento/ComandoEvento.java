package com.portex.miantorcha.infraestructura.controlador.comando.evento;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ComandoEvento {

    private Long id;
    private String urlBanner;
    private String urlActividad;
    private Long idTipoActividad;
    private LocalDate fechaRealizacion;
    private String descripcionOtro;
}
