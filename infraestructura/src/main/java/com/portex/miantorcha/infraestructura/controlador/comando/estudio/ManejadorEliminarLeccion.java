package com.portex.miantorcha.infraestructura.controlador.comando.estudio;

import com.portex.miantorcha.dominio.servicio.estudio.ServicioEliminarLeccionEstudio;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ManejadorEliminarLeccion {

    private final ServicioEliminarLeccionEstudio servicioEliminarLeccionEstudio;

    public ManejadorEliminarLeccion(ServicioEliminarLeccionEstudio servicioEliminarLeccionEstudio) {
        this.servicioEliminarLeccionEstudio = servicioEliminarLeccionEstudio;
    }

    @Transactional
    public void ejecutar(Long idEstudioBiblico, Long idLeccion) {
        this.servicioEliminarLeccionEstudio.ejecutar(idEstudioBiblico, idLeccion);
    }
}
