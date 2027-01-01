package com.portex.miantorcha.dominio.servicio.evento;

import com.portex.compartido.dominio.excepcion.ExcepcionSinDatos;
import com.portex.miantorcha.dominio.modelo.entidad.Evento;
import com.portex.miantorcha.dominio.puerto.dao.DaoEvento;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioEvento;

public class ServicioCrearEvento {

    private final DaoEvento daoEvento;
    private final RepositorioEvento repositorioEvento;

    public ServicioCrearEvento(DaoEvento daoEvento, RepositorioEvento repositorioEvento) {
        this.daoEvento = daoEvento;
        this.repositorioEvento = repositorioEvento;
    }

    public Long ejecutar(Evento evento) {
        validarTipoActividad(evento.getIdTipoActividad());
        return repositorioEvento.crear(evento);
    }

    private void validarTipoActividad(Long idTipoActividad) {
        if (!daoEvento.existeTipoActividad(idTipoActividad)) {
            throw new ExcepcionSinDatos("El tipo de actividad indicado no existe.");
        }
    }
}
