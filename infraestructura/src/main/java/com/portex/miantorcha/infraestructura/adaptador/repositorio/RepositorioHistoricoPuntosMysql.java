package com.portex.miantorcha.infraestructura.adaptador.repositorio;

import com.portex.compartido.infraestructura.jbdc.CustomNamedParameterJdbcTemplate;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioHistoricoPuntos;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class RepositorioHistoricoPuntosMysql implements RepositorioHistoricoPuntos {

    private final CustomNamedParameterJdbcTemplate jdbcTemplate;

    public RepositorioHistoricoPuntosMysql(CustomNamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public boolean registrar(String idUsuario, String tipoEvento, String referencia,
                             int puntosGanados, int puntosPerdidos) {
        if (puntosGanados < 0 || puntosPerdidos < 0 || tipoEvento == null || referencia == null) {
            throw new IllegalArgumentException("El evento y los puntos del historial deben ser válidos");
        }

        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("idUsuario", idUsuario)
                .addValue("tipoEvento", tipoEvento)
                .addValue("referencia", referencia);
        List<Long> antorchas = jdbcTemplate.getNamedParameterJdbcTemplate().query(
                "SELECT id FROM mi_antorcha.antorcha WHERE id_usuario = :idUsuario FOR UPDATE",
                parametros, (rs, rowNum) -> rs.getLong("id"));
        if (antorchas.isEmpty()) {
            throw new IllegalStateException("El usuario no tiene una antorcha");
        }
        Long idAntorcha = antorchas.get(0);
        parametros.addValue("idAntorcha", idAntorcha);

        List<Long> eventosRegistrados = jdbcTemplate.getNamedParameterJdbcTemplate().query(
                "SELECT id FROM mi_antorcha.historial_puntos_antorcha " +
                        "WHERE id_antorcha = :idAntorcha AND tipo_evento = :tipoEvento " +
                        "AND referencia = :referencia FOR UPDATE",
                parametros, (rs, rowNum) -> rs.getLong("id"));
        if (!eventosRegistrados.isEmpty()) {
            return false;
        }

        List<PuntosAcumulados> puntosActuales = jdbcTemplate.getNamedParameterJdbcTemplate().query(
                "SELECT puntos_ganados_acumulados, puntos_perdidos_acumulados " +
                        "FROM mi_antorcha.historial_puntos_antorcha " +
                        "WHERE id_antorcha = :idAntorcha ORDER BY id DESC LIMIT 1 FOR UPDATE",
                parametros, (rs, rowNum) -> new PuntosAcumulados(
                        rs.getInt("puntos_ganados_acumulados"),
                        rs.getInt("puntos_perdidos_acumulados")));
        int puntosGanadosAcumulados = puntosActuales.isEmpty()
                ? 0 : puntosActuales.get(0).puntosGanados();
        int puntosPerdidosAcumulados = puntosActuales.isEmpty()
                ? 0 : puntosActuales.get(0).puntosPerdidos();
        puntosGanadosAcumulados = Math.addExact(puntosGanadosAcumulados, puntosGanados);
        puntosPerdidosAcumulados = Math.addExact(puntosPerdidosAcumulados, puntosPerdidos);
        int puntosDisponibles = (int) Math.max(0L,
                (long) puntosGanadosAcumulados - puntosPerdidosAcumulados);

        parametros.addValue("puntosGanadosAcumulados", puntosGanadosAcumulados)
                .addValue("puntosPerdidosAcumulados", puntosPerdidosAcumulados)
                .addValue("puntosDisponibles", puntosDisponibles);
        jdbcTemplate.getNamedParameterJdbcTemplate().update(
                "INSERT INTO mi_antorcha.historial_puntos_antorcha " +
                        "(id_antorcha, tipo_evento, referencia, puntos_ganados_acumulados, " +
                        "puntos_perdidos_acumulados, puntos_disponibles) " +
                        "VALUES (:idAntorcha, :tipoEvento, :referencia, :puntosGanadosAcumulados, " +
                        ":puntosPerdidosAcumulados, :puntosDisponibles)",
                parametros);
        return true;
    }

    private record PuntosAcumulados(int puntosGanados, int puntosPerdidos) {
    }
}
