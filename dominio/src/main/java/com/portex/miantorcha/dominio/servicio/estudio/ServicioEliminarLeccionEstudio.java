package com.portex.miantorcha.dominio.servicio.estudio;

import com.portex.compartido.dominio.excepcion.ExcepcionSinDatos;
import com.portex.miantorcha.dominio.puerto.dao.DaoEstudioBiblico;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioEstudioBiblico;

public class ServicioEliminarLeccionEstudio {

    private final RepositorioEstudioBiblico repositorioEstudioBiblico;
    private final DaoEstudioBiblico daoEstudioBiblico;

    public ServicioEliminarLeccionEstudio(RepositorioEstudioBiblico repositorioEstudioBiblico,
                                          DaoEstudioBiblico daoEstudioBiblico) {
        this.repositorioEstudioBiblico = repositorioEstudioBiblico;
        this.daoEstudioBiblico = daoEstudioBiblico;
    }

    public void ejecutar(Long idEstudioBiblico, Long idLeccion) {
        var leccion = this.daoEstudioBiblico.consultarLeccionPorId(idLeccion);
        if (leccion == null || !idEstudioBiblico.equals(leccion.getIdEstudioBiblico())) {
            throw new ExcepcionSinDatos("La lección que intenta eliminar no existe en el estudio bíblico indicado.");
        }

        this.repositorioEstudioBiblico.eliminarLeccion(idLeccion);
        Integer cantidadLecciones = this.daoEstudioBiblico.contarLeccionesPorEstudio(idEstudioBiblico);
        if (cantidadLecciones == null) {
            throw new IllegalStateException("No fue posible calcular la cantidad de lecciones del estudio bíblico.");
        }
        this.repositorioEstudioBiblico.actualizarContadorLecciones(idEstudioBiblico, cantidadLecciones);
    }
}
