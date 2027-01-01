package com.portex.miantorcha.infraestructura.controlador.comando.evento;

import com.portex.compartido.aplicacion.ComandoRespuesta;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eventos")
@PreAuthorize("hasRole('ADMIN')")
public class ComandoControladorEvento {

    private final ManejadorCrearEvento manejadorCrearEvento;
    private final ManejadorActualizarEvento manejadorActualizarEvento;
    private final ManejadorEliminarEvento manejadorEliminarEvento;

    public ComandoControladorEvento(ManejadorCrearEvento manejadorCrearEvento,
                                    ManejadorActualizarEvento manejadorActualizarEvento,
                                    ManejadorEliminarEvento manejadorEliminarEvento) {
        this.manejadorCrearEvento = manejadorCrearEvento;
        this.manejadorActualizarEvento = manejadorActualizarEvento;
        this.manejadorEliminarEvento = manejadorEliminarEvento;
    }

    @PostMapping
    public ComandoRespuesta<Long> crear(@RequestBody ComandoEvento comando) {
        return manejadorCrearEvento.ejecutar(comando);
    }

    @PutMapping("/{id}")
    public void actualizar(@PathVariable Long id, @RequestBody ComandoEvento comando) {
        manejadorActualizarEvento.ejecutar(id, comando);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        manejadorEliminarEvento.ejecutar(id);
    }
}
