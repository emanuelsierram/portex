package com.portex.miantorcha.infraestructura.controlador.comando.estudio;

import com.portex.miantorcha.dominio.servicio.estudio.ServicioActualizarLeccionEstudio;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ManejadorActualizarLeccion {

    private final ServicioActualizarLeccionEstudio servicioActualizarLeccionEstudio;
    private final FabricaHistoricoLeccion fabricaHistoricoLeccion;

    public ManejadorActualizarLeccion(ServicioActualizarLeccionEstudio servicioActualizarLeccionEstudio,
                                      FabricaHistoricoLeccion fabricaHistoricoLeccion) {
        this.servicioActualizarLeccionEstudio = servicioActualizarLeccionEstudio;
        this.fabricaHistoricoLeccion = fabricaHistoricoLeccion;
    }

    @Transactional
    public void ejecutar(ComandoHistoricoLeccion comando, Long idEstudioBiblico, Long idLeccion) {
        var leccion = this.fabricaHistoricoLeccion.crear(comando, idLeccion, idEstudioBiblico);
        this.servicioActualizarLeccionEstudio.ejecutar(leccion);
    }
}
