package com.portex.miantorcha.dominio.modelo.dto;

import lombok.Getter;

@Getter
public class DtoAntorcha {

    private Long id;
    private Integer nivel;
    private String idUsuario;
    private Integer totalPuntos;
    private Integer porcentajeProgreso;
    private Integer puntosSiguienteNivel;
    private boolean mitadNivelAlcanzada;
    private String descripcion;
    private String icono;

    public DtoAntorcha(Long id, Integer nivel, String idUsuario) {
        this(id, nivel, idUsuario, 0, 0, null, false);
    }

    public DtoAntorcha(Long id, Integer nivel, String idUsuario, Integer totalPuntos,
                       Integer porcentajeProgreso, Integer puntosSiguienteNivel) {
        this(id, nivel, idUsuario, totalPuntos, porcentajeProgreso, puntosSiguienteNivel, false);
    }

    public DtoAntorcha(Long id, Integer nivel, String idUsuario, Integer totalPuntos,
                       Integer porcentajeProgreso, Integer puntosSiguienteNivel,
                       boolean mitadNivelAlcanzada) {
        this(id, nivel, idUsuario, totalPuntos, porcentajeProgreso, puntosSiguienteNivel,
                mitadNivelAlcanzada, null, null);
    }

    public DtoAntorcha(Long id, Integer nivel, String idUsuario, Integer totalPuntos,
                       Integer porcentajeProgreso, Integer puntosSiguienteNivel,
                       String descripcion, String icono) {
        this(id, nivel, idUsuario, totalPuntos, porcentajeProgreso, puntosSiguienteNivel,
                false, descripcion, icono);
    }

    private DtoAntorcha(Long id, Integer nivel, String idUsuario, Integer totalPuntos,
                        Integer porcentajeProgreso, Integer puntosSiguienteNivel,
                        boolean mitadNivelAlcanzada, String descripcion, String icono) {
        this.id = id;
        this.nivel = nivel;
        this.idUsuario = idUsuario;
        this.totalPuntos = totalPuntos;
        this.porcentajeProgreso = porcentajeProgreso;
        this.puntosSiguienteNivel = puntosSiguienteNivel;
        this.mitadNivelAlcanzada = mitadNivelAlcanzada;
        this.descripcion = descripcion;
        this.icono = icono;
    }
}
