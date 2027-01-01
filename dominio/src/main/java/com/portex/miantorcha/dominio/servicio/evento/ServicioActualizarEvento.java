package com.portex.miantorcha.dominio.servicio.evento;

import com.portex.compartido.dominio.excepcion.ExcepcionSinDatos;
import com.portex.miantorcha.dominio.modelo.entidad.Evento;
import com.portex.miantorcha.dominio.puerto.dao.DaoEvento;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioEvento;

public class ServicioActualizarEvento {

    private final DaoEvento daoEvento;
    private final RepositorioEvento repositorioEvento;

    public ServicioActualizarEvento(DaoEvento daoEvento, RepositorioEvento repositorioEvento) {
        this.daoEvento = daoEvento;
        this.repositorioEvento = repositorioEvento;
    }

    public void ejecutar(Evento evento) {
        if (daoEvento.consultarPorId(evento.getId()) == null) {
            throw new ExcepcionSinDatos("El evento que intenta actualizar no existe.");
        }
        if (!daoEvento.existeTipoActividad(evento.getIdTipoActividad())) {
            throw new ExcepcionSinDatos("El tipo de actividad indicado no existe.");
        }
        repositorioEvento.actualizar(evento);
    }
}
