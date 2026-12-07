package com.portex.miantorcha.dominio.puerto.repositorio;

public interface RepositorioHistoricoPuntos {

    boolean registrar(String idUsuario, String tipoEvento, String referencia,
                      int puntosGanados, int puntosPerdidos);

}
