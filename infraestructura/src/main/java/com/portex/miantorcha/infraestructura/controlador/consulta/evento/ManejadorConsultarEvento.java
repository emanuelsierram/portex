package com.portex.miantorcha.infraestructura.controlador.consulta.evento;

import com.portex.miantorcha.dominio.modelo.dto.DtoEvento;
import com.portex.miantorcha.dominio.puerto.dao.DaoEvento;
import org.springframework.stereotype.Component;

@Component
public class ManejadorConsultarEvento {

    private final DaoEvento daoEvento;

    public ManejadorConsultarEvento(DaoEvento daoEvento) {
        this.daoEvento = daoEvento;
    }

    public DtoEvento consultarUltimo() {
        return daoEvento.consultarUltimo();
    }
}
