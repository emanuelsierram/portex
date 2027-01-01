package com.portex.miantorcha.dominio.puerto.dao;

import com.portex.miantorcha.dominio.modelo.dto.DtoEvento;

public interface DaoEvento {

    DtoEvento consultarUltimo();

    DtoEvento consultarPorId(Long id);

    boolean existeTipoActividad(Long idTipoActividad);
}
