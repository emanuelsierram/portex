package com.portex.miantorcha.infraestructura.adaptador.dao.actividad;

import com.portex.compartido.infraestructura.jbdc.CustomNamedParameterJdbcTemplate;
import com.portex.miantorcha.dominio.modelo.dto.DtoActividad;
import com.portex.miantorcha.dominio.modelo.dto.DtoTipoActividad;
import com.portex.miantorcha.dominio.puerto.dao.DaoActividad;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class DaoActividadMysql implements DaoActividad {

    private final CustomNamedParameterJdbcTemplate jdbcTemplate;

    public DaoActividadMysql(CustomNamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<DtoTipoActividad> listarTiposActivos() {
        return jdbcTemplate.getNamedParameterJdbcTemplate().query(
                "SELECT id, codigo, nombre, puntos, icono, activo FROM mi_antorcha.tipos_actividad WHERE activo = TRUE ORDER BY id",
                new MapeoTipoActividad());
    }

    @Override
    public DtoTipoActividad consultarTipoPorId(Long id) {
        List<DtoTipoActividad> tipos = jdbcTemplate.getNamedParameterJdbcTemplate().query(
                "SELECT id, codigo, nombre, puntos, icono, activo FROM mi_antorcha.tipos_actividad WHERE id = :id",
                new MapSqlParameterSource("id", id), new MapeoTipoActividad());
        return tipos.isEmpty() ? null : tipos.get(0);
    }

    @Override
    public DtoActividad consultarPorId(Long id) {
        List<DtoActividad> actividades = jdbcTemplate.getNamedParameterJdbcTemplate().query(sqlBase()
                        + " WHERE a.id = :id",
                new MapSqlParameterSource("id", id), new MapeoActividad());
        return actividades.isEmpty() ? null : actividades.get(0);
    }

    @Override
    public List<DtoActividad> listarPorUsuario(String idUsuario) {
        return jdbcTemplate.getNamedParameterJdbcTemplate().query(sqlBase()
                        + " WHERE a.id_usuario = :idUsuario ORDER BY a.fecha_realizacion DESC, a.id DESC",
                new MapSqlParameterSource("idUsuario", idUsuario), new MapeoActividad());
    }

    @Override
    public List<DtoActividad> consultarPendientesVencidas(LocalDate fecha) {
        return jdbcTemplate.getNamedParameterJdbcTemplate().query(sqlBase()
                        + " WHERE a.estado <> 'HECHO' AND a.fecha_realizacion < :fecha",
                new MapSqlParameterSource("fecha", fecha), new MapeoActividad());
    }

    @Override
    public int contarNoHechasPorUsuarioYFecha(String idUsuario, LocalDate fecha) {
        Integer cantidad = jdbcTemplate.getNamedParameterJdbcTemplate().queryForObject(
                "SELECT COUNT(*) FROM mi_antorcha.actividades " +
                        "WHERE id_usuario = :idUsuario AND fecha_realizacion = :fecha AND estado <> 'HECHO'",
                new MapSqlParameterSource()
                        .addValue("idUsuario", idUsuario)
                        .addValue("fecha", fecha),
                Integer.class);
        return cantidad;
    }

    private String sqlBase() {
        return "SELECT a.id, a.id_usuario, a.id_tipo_actividad, t.codigo, t.nombre, t.icono, " +
                "a.descripcion_otro, a.estado, a.fecha_realizacion, a.informar_obra, " +
                "a.observaciones, a.puntos " +
                "FROM mi_antorcha.actividades a " +
                "JOIN mi_antorcha.tipos_actividad t ON t.id = a.id_tipo_actividad";
    }
}
