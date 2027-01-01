package com.portex.miantorcha.infraestructura.adaptador.dao.evento;

import com.portex.compartido.infraestructura.jbdc.CustomNamedParameterJdbcTemplate;
import com.portex.miantorcha.dominio.modelo.dto.DtoEvento;
import com.portex.miantorcha.dominio.puerto.dao.DaoEvento;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DaoEventoMysql implements DaoEvento {

    private final CustomNamedParameterJdbcTemplate jdbcTemplate;

    public DaoEventoMysql(CustomNamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public DtoEvento consultarUltimo() {
        List<DtoEvento> eventos = jdbcTemplate.getNamedParameterJdbcTemplate().query(
                sqlBase() + " ORDER BY id DESC LIMIT 1",
                new MapeoEvento());
        return eventos.isEmpty() ? null : eventos.get(0);
    }

    @Override
    public DtoEvento consultarPorId(Long id) {
        List<DtoEvento> eventos = jdbcTemplate.getNamedParameterJdbcTemplate().query(
                sqlBase() + " WHERE id = :id",
                new MapSqlParameterSource("id", id),
                new MapeoEvento());
        return eventos.isEmpty() ? null : eventos.get(0);
    }

    @Override
    public boolean existeTipoActividad(Long idTipoActividad) {
        Integer cantidad = jdbcTemplate.getNamedParameterJdbcTemplate().queryForObject(
                "SELECT COUNT(*) FROM mi_antorcha.tipos_actividad WHERE id = :idTipoActividad",
                new MapSqlParameterSource("idTipoActividad", idTipoActividad),
                Integer.class);
        return cantidad != null && cantidad > 0;
    }

    private String sqlBase() {
        return "SELECT id, url_banner, url_actividad, id_tipo_actividad, fecha_realizacion, descripcion_otro " +
                "FROM mi_antorcha.eventos";
    }
}
