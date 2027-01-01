package com.portex.miantorcha.dominio.servicio.evento;

import com.portex.compartido.dominio.excepcion.ExcepcionSinDatos;
import com.portex.miantorcha.dominio.puerto.dao.DaoEvento;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioEvento;

public class ServicioEliminarEvento {

    private final DaoEvento daoEvento;
    private final RepositorioEvento repositorioEvento;

    public ServicioEliminarEvento(DaoEvento daoEvento, RepositorioEvento repositorioEvento) {
        this.daoEvento = daoEvento;
        this.repositorioEvento = repositorioEvento;
    }

    public void ejecutar(Long id) {
        if (daoEvento.consultarPorId(id) == null) {
            throw new ExcepcionSinDatos("El evento que intenta eliminar no existe.");
        }
        repositorioEvento.eliminar(id);
    }
}
