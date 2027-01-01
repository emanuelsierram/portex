package com.portex.miantorcha.infraestructura.controlador.comando.evento;

import com.portex.miantorcha.dominio.modelo.entidad.Evento;
import org.springframework.stereotype.Component;

@Component
public class FabricaEvento {

    public Evento crear(ComandoEvento comando) {
        return new Evento(
                comando.getId(),
                comando.getUrlBanner(),
                comando.getUrlActividad(),
                comando.getIdTipoActividad(),
                comando.getFechaRealizacion(),
                comando.getDescripcionOtro());
    }
}
