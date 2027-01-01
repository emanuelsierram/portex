package com.portex.miantorcha.infraestructura.adaptador.repositorio;

import com.portex.compartido.infraestructura.jbdc.CustomNamedParameterJdbcTemplate;
import com.portex.miantorcha.dominio.modelo.entidad.Evento;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioEvento;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioEventoMysql implements RepositorioEvento {

    private final CustomNamedParameterJdbcTemplate jdbcTemplate;

    public RepositorioEventoMysql(CustomNamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long crear(Evento evento) {
        String sql = "INSERT INTO mi_antorcha.eventos " +
                "(url_banner, url_actividad, id_tipo_actividad, fecha_realizacion, descripcion_otro) " +
                "VALUES (:urlBanner, :urlActividad, :idTipoActividad, :fechaRealizacion, :descripcionOtro)";
        return jdbcTemplate.crear(evento, sql);
    }

    @Override
    public void actualizar(Evento evento) {
        String sql = "UPDATE mi_antorcha.eventos SET url_banner = :urlBanner, " +
                "url_actividad = :urlActividad, id_tipo_actividad = :idTipoActividad, " +
                "fecha_realizacion = :fechaRealizacion, descripcion_otro = :descripcionOtro " +
                "WHERE id = :id";
        jdbcTemplate.actualizar(evento, sql);
    }

    @Override
    public void eliminar(Long id) {
        String sql = "DELETE FROM mi_antorcha.eventos WHERE id = :id";
        jdbcTemplate.getNamedParameterJdbcTemplate().update(
                sql, new MapSqlParameterSource("id", id));
    }
}
