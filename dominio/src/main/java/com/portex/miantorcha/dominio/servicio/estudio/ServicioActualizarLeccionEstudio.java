package com.portex.miantorcha.dominio.servicio.estudio;

import com.portex.compartido.dominio.excepcion.ExcepcionSinDatos;
import com.portex.miantorcha.dominio.modelo.entidad.HistoricoLeccion;
import com.portex.miantorcha.dominio.puerto.dao.DaoEstudioBiblico;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioEstudioBiblico;

public class ServicioActualizarLeccionEstudio {

    private final RepositorioEstudioBiblico repositorioEstudioBiblico;
    private final DaoEstudioBiblico daoEstudioBiblico;

    public ServicioActualizarLeccionEstudio(RepositorioEstudioBiblico repositorioEstudioBiblico,
                                            DaoEstudioBiblico daoEstudioBiblico) {
        this.repositorioEstudioBiblico = repositorioEstudioBiblico;
        this.daoEstudioBiblico = daoEstudioBiblico;
    }

    public void ejecutar(HistoricoLeccion leccion) {
        var leccionExistente = this.daoEstudioBiblico.consultarLeccionPorId(leccion.getId());
        if (leccionExistente == null
                || !leccion.getIdEstudioBiblico().equals(leccionExistente.getIdEstudioBiblico())) {
            throw new ExcepcionSinDatos("La lección que intenta actualizar no existe en el estudio bíblico indicado.");
        }

        this.repositorioEstudioBiblico.actualizarLeccion(leccion);
    }
}
