package com.portex.miantorcha.infraestructura.controlador.consulta.evento;

import com.portex.miantorcha.dominio.modelo.dto.DtoEvento;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eventos")
public class ConsultaControladorEvento {

    private final ManejadorConsultarEvento manejadorConsultarEvento;

    public ConsultaControladorEvento(ManejadorConsultarEvento manejadorConsultarEvento) {
        this.manejadorConsultarEvento = manejadorConsultarEvento;
    }

    @GetMapping
    public ResponseEntity<DtoEvento> consultarUltimo() {
        DtoEvento evento = manejadorConsultarEvento.consultarUltimo();
        return evento == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(evento);
    }
}
