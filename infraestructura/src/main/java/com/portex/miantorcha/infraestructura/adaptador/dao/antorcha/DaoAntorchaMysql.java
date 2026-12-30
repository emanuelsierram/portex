package com.portex.miantorcha.infraestructura.adaptador.dao.antorcha;

import com.portex.compartido.infraestructura.jbdc.CustomNamedParameterJdbcTemplate;
import com.portex.miantorcha.dominio.modelo.dto.DtoAntorcha;
import com.portex.miantorcha.dominio.modelo.dto.DtoProgresoAntorcha;
import com.portex.miantorcha.dominio.puerto.dao.DaoAntorcha;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class DaoAntorchaMysql implements DaoAntorcha {

    private static final String SQL_CONSULTAR_POR_ID =
            "SELECT id, nivel, id_usuario FROM mi_antorcha.antorcha WHERE id = :id";
    private static final String SQL_CONSULTAR_POR_USUARIO_ID =
            "SELECT id, nivel, id_usuario FROM mi_antorcha.antorcha WHERE id_usuario = :idUsuario";
    private static final String SQL_CONSULTAR_NIVEL =
            "SELECT descripcion, icono FROM mi_antorcha.niveles_antorcha WHERE nivel = :nivel";

    private final CustomNamedParameterJdbcTemplate jdbcTemplate;

    public DaoAntorchaMysql(CustomNamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public DtoAntorcha consultarPorId(Long id) {
        MapSqlParameterSource parametros = new MapSqlParameterSource("id", id);
        List<DtoAntorcha> resultados = jdbcTemplate.getNamedParameterJdbcTemplate()
                .query(SQL_CONSULTAR_POR_ID, parametros, new MapeoAntorcha());
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    @Override
    public DtoAntorcha consultarPorUsuarioId(String idUsuario) {
        MapSqlParameterSource parametros = new MapSqlParameterSource("idUsuario", idUsuario);
        List<DtoAntorcha> resultados = jdbcTemplate.getNamedParameterJdbcTemplate()
                .query(SQL_CONSULTAR_POR_USUARIO_ID, parametros, new MapeoAntorcha());
        if (resultados.isEmpty()) {
            return null;
        }
        DtoAntorcha antorcha = resultados.get(0);
        DtoProgresoAntorcha progresoAntorcha = consultarProgresoAntorcha(idUsuario);
        int total = progresoAntorcha.getTotalPuntos();
        int nivel = progresoAntorcha.getNivel();
        Integer siguiente = progresoAntorcha.getPuntosSiguienteNivel();
        int progreso = siguiente == null ? 100 : Math.min(100, Math.max(0,
                (total - progresoAntorcha.getPuntosMinimosNivel()) * 100
                        / (siguiente - progresoAntorcha.getPuntosMinimosNivel())));
        MapSqlParameterSource parametrosNivel = new MapSqlParameterSource("nivel", nivel);
        DtoNivelAntorcha detalleNivel = jdbcTemplate.getNamedParameterJdbcTemplate()
                .queryForObject(SQL_CONSULTAR_NIVEL, parametrosNivel,
                        (rs, rowNum) -> new DtoNivelAntorcha(
                                rs.getString("descripcion"), rs.getString("icono")));
        return new DtoAntorcha(antorcha.getId(), nivel, idUsuario, total, progreso, siguiente,
                detalleNivel.descripcion, detalleNivel.icono);
    }

    @Override
    public DtoProgresoAntorcha consultarProgresoAntorcha(String idUsuario) {
        String sql = "SELECT puntos.total_puntos, puntos.puntos_anteriores, " +
                "COALESCE((SELECT nivel FROM mi_antorcha.niveles_antorcha " +
                "WHERE puntos_minimos <= puntos.total_puntos ORDER BY puntos_minimos DESC LIMIT 1), 0) AS nivel, " +
                "COALESCE((SELECT puntos_minimos FROM mi_antorcha.niveles_antorcha " +
                "WHERE puntos_minimos <= puntos.total_puntos ORDER BY puntos_minimos DESC LIMIT 1), 0) " +
                "AS puntos_minimos_nivel, " +
                "(SELECT puntos_minimos FROM mi_antorcha.niveles_antorcha " +
                "WHERE puntos_minimos > puntos.total_puntos ORDER BY puntos_minimos ASC LIMIT 1) " +
                "AS puntos_siguiente_nivel " +
                "FROM (SELECT COALESCE((SELECT puntos_disponibles " +
                "FROM mi_antorcha.historial_puntos_antorcha " +
                "WHERE id_antorcha = antorcha.id ORDER BY id DESC LIMIT 1), 0) AS total_puntos, " +
                "COALESCE((SELECT puntos_disponibles " +
                "FROM mi_antorcha.historial_puntos_antorcha " +
                "WHERE id_antorcha = antorcha.id ORDER BY id DESC LIMIT 1 OFFSET 1), 0) " +
                "AS puntos_anteriores " +
                "FROM mi_antorcha.antorcha antorcha WHERE id_usuario = :idUsuario) puntos";
        MapSqlParameterSource parametros = new MapSqlParameterSource("idUsuario", idUsuario);
        return jdbcTemplate.getNamedParameterJdbcTemplate().queryForObject(sql, parametros,
                (rs, rowNum) -> new DtoProgresoAntorcha(
                        rs.getInt("total_puntos"),
                        rs.getInt("nivel"),
                        rs.getInt("puntos_minimos_nivel"),
                        rs.getObject("puntos_siguiente_nivel", Integer.class),
                        rs.getInt("puntos_anteriores")));
    }

    @Override
    public List<String> consultarUsuariosSinActividadHecha(LocalDate fechaInicio, LocalDate fechaFin) {
        String sql = "SELECT antorcha.id_usuario FROM mi_antorcha.antorcha antorcha " +
                "WHERE NOT EXISTS (SELECT 1 FROM mi_antorcha.actividades actividad " +
                "WHERE actividad.id_usuario = antorcha.id_usuario AND actividad.estado = 'HECHO' " +
                "AND actividad.fecha_realizacion BETWEEN :fechaInicio AND :fechaFin)";
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("fechaInicio", fechaInicio)
                .addValue("fechaFin", fechaFin);
        return jdbcTemplate.getNamedParameterJdbcTemplate().query(sql, parametros,
                (rs, rowNum) -> rs.getString("id_usuario"));
    }

    private static class DtoNivelAntorcha {
        private final String descripcion;
        private final String icono;

        private DtoNivelAntorcha(String descripcion, String icono) {
            this.descripcion = descripcion;
            this.icono = icono;
        }
    }
}
