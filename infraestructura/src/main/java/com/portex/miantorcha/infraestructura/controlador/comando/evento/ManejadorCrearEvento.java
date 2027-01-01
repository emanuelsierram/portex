package com.portex.miantorcha.infraestructura.controlador.comando.evento;

import com.portex.compartido.aplicacion.ComandoRespuesta;
import com.portex.miantorcha.dominio.servicio.evento.ServicioCrearEvento;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ManejadorCrearEvento {

    private final ServicioCrearEvento servicioCrearEvento;
    private final FabricaEvento fabricaEvento;

    public ManejadorCrearEvento(ServicioCrearEvento servicioCrearEvento, FabricaEvento fabricaEvento) {
        this.servicioCrearEvento = servicioCrearEvento;
        this.fabricaEvento = fabricaEvento;
    }

    @Transactional
    public ComandoRespuesta<Long> ejecutar(ComandoEvento comando) {
        return new ComandoRespuesta<>(servicioCrearEvento.ejecutar(fabricaEvento.crear(comando)));
    }
}
