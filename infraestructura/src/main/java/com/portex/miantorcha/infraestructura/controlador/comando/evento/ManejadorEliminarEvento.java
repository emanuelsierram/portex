package com.portex.miantorcha.infraestructura.controlador.comando.evento;

import com.portex.miantorcha.dominio.servicio.evento.ServicioEliminarEvento;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ManejadorEliminarEvento {

    private final ServicioEliminarEvento servicioEliminarEvento;

    public ManejadorEliminarEvento(ServicioEliminarEvento servicioEliminarEvento) {
        this.servicioEliminarEvento = servicioEliminarEvento;
    }

    @Transactional
    public void ejecutar(Long id) {
        servicioEliminarEvento.ejecutar(id);
    }
}
