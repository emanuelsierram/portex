package com.portex.miantorcha.dominio.modelo.dto;

import lombok.Getter;

@Getter
public class DtoProgresoAntorcha {

    private Integer totalPuntos;
    private Integer nivel;
    private Integer puntosMinimosNivel;
    private Integer puntosSiguienteNivel;
    private Integer puntosAnteriores;

    public DtoProgresoAntorcha(Integer totalPuntos, Integer nivel, Integer puntosMinimosNivel,
                               Integer puntosSiguienteNivel, Integer puntosAnteriores) {
        this.totalPuntos = totalPuntos;
        this.nivel = nivel;
        this.puntosMinimosNivel = puntosMinimosNivel;
        this.puntosSiguienteNivel = puntosSiguienteNivel;
        this.puntosAnteriores = puntosAnteriores;
    }

    public DtoProgresoAntorcha(Integer totalPuntos, Integer nivel, Integer puntosMinimosNivel,
                               Integer puntosSiguienteNivel) {
        this(totalPuntos, nivel, puntosMinimosNivel, puntosSiguienteNivel, 0);
    }
}
