package com.portex.miantorcha.infraestructura.adaptador.dao.evento;

import com.portex.miantorcha.dominio.modelo.dto.DtoEvento;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MapeoEvento implements RowMapper<DtoEvento> {

    @Override
    public DtoEvento mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new DtoEvento(
                rs.getLong("id"),
                rs.getString("url_banner"),
                rs.getString("url_actividad"),
                rs.getLong("id_tipo_actividad"),
                rs.getObject("fecha_realizacion", java.time.LocalDate.class),
                rs.getString("descripcion_otro"));
    }
}
