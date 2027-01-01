package com.portex.miantorcha.infraestructura.controlador.comando.evento;

import com.portex.miantorcha.dominio.modelo.entidad.Evento;
import com.portex.miantorcha.dominio.servicio.evento.ServicioActualizarEvento;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ManejadorActualizarEvento {

    private final ServicioActualizarEvento servicioActualizarEvento;
    private final FabricaEvento fabricaEvento;

    public ManejadorActualizarEvento(ServicioActualizarEvento servicioActualizarEvento, FabricaEvento fabricaEvento) {
        this.servicioActualizarEvento = servicioActualizarEvento;
        this.fabricaEvento = fabricaEvento;
    }

    @Transactional
    public void ejecutar(Long id, ComandoEvento comando) {
        comando.setId(id);
        Evento evento = fabricaEvento.crear(comando);
        servicioActualizarEvento.ejecutar(evento);
    }
}
