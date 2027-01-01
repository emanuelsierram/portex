package com.portex.miantorcha.dominio.puerto.repositorio;

import com.portex.miantorcha.dominio.modelo.entidad.Evento;

public interface RepositorioEvento {

    Long crear(Evento evento);

    void actualizar(Evento evento);

    void eliminar(Long id);
}
