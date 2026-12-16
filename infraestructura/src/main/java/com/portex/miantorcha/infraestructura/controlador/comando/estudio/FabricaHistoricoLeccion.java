package com.portex.miantorcha.infraestructura.controlador.comando.estudio;

import com.portex.miantorcha.dominio.modelo.entidad.HistoricoLeccion;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class FabricaHistoricoLeccion {

    public HistoricoLeccion crear(ComandoHistoricoLeccion comando) {
        return crear(comando, null, comando.getIdEstudioBiblico());
    }

    public HistoricoLeccion crear(ComandoHistoricoLeccion comando, Long idLeccion, Long idEstudioBiblico) {
        return new HistoricoLeccion(
                idLeccion,
                comando.getContadorSemana(),
                idEstudioBiblico,
                comando.getFechaEstudio() != null ? comando.getFechaEstudio() : LocalDateTime.now(),
                comando.getIdActividad(),
                comando.getObservacion()
        );
    }
}