package com.portex.miantorcha.infraestructura.controlador.comando.estudio;

import com.portex.compartido.aplicacion.ComandoRespuesta;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/estudios-biblicos")
public class ComandoControladorEstudioBiblico {

    private final ManejadorCrearEstudioBiblico manejadorCrearEstudioBiblico;
    private final ManejadorActualizarEstudioBiblico manejadorActualizarEstudioBiblico;
    private final ManejadorEliminarEstudioBiblico manejadorEliminarEstudioBiblico;

    private final ManejadorRegistrarLeccion manejadorRegistrarLeccion;
    private final ManejadorActualizarLeccion manejadorActualizarLeccion;
    private final ManejadorEliminarLeccion manejadorEliminarLeccion;

    public ComandoControladorEstudioBiblico(ManejadorCrearEstudioBiblico manejadorCrearEstudioBiblico,
                                            ManejadorActualizarEstudioBiblico manejadorActualizarEstudioBiblico,
                                            ManejadorEliminarEstudioBiblico manejadorEliminarEstudioBiblico,
                                            ManejadorRegistrarLeccion manejadorRegistrarLeccion,
                                            ManejadorActualizarLeccion manejadorActualizarLeccion,
                                            ManejadorEliminarLeccion manejadorEliminarLeccion) {
        this.manejadorCrearEstudioBiblico = manejadorCrearEstudioBiblico;
        this.manejadorActualizarEstudioBiblico = manejadorActualizarEstudioBiblico;
        this.manejadorEliminarEstudioBiblico = manejadorEliminarEstudioBiblico;
        this.manejadorRegistrarLeccion = manejadorRegistrarLeccion;
        this.manejadorActualizarLeccion = manejadorActualizarLeccion;
        this.manejadorEliminarLeccion = manejadorEliminarLeccion;
    }

    @PostMapping
    public ComandoRespuesta<Long> crear(@RequestBody ComandoEstudioBiblico comando) {
        return this.manejadorCrearEstudioBiblico.ejecutar(comando);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@seguridadEstudio.puedeConsultarLeccionesPorEstudio(#id, authentication)")
    public void actualizar(@RequestBody ComandoEstudioBiblico comando, @PathVariable Long id) {
        this.manejadorActualizarEstudioBiblico.ejecutar(comando, id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@seguridadEstudio.puedeConsultarLeccionesPorEstudio(#id, authentication)")
    public void eliminar(@PathVariable Long id) {
        this.manejadorEliminarEstudioBiblico.ejecutar(id);
    }

    @PostMapping("/lecciones")
    @PreAuthorize("@seguridadEstudio.puedeConsultarLeccionesPorEstudio(#comando.idEstudioBiblico, authentication)")
    public ComandoRespuesta<Long> registrarLeccion(@RequestBody ComandoHistoricoLeccion comando) {
        return this.manejadorRegistrarLeccion.ejecutar(comando);
    }

    @PutMapping("/{idEstudioBiblico}/lecciones/{idLeccion}")
    @PreAuthorize("@seguridadEstudio.puedeModificarLeccion(#idEstudioBiblico, #idLeccion, authentication)")
    public void actualizarLeccion(@PathVariable Long idEstudioBiblico,
                                  @PathVariable Long idLeccion,
                                  @RequestBody ComandoHistoricoLeccion comando) {
        this.manejadorActualizarLeccion.ejecutar(comando, idEstudioBiblico, idLeccion);
    }

    @DeleteMapping("/{idEstudioBiblico}/lecciones/{idLeccion}")
    @PreAuthorize("@seguridadEstudio.puedeModificarLeccion(#idEstudioBiblico, #idLeccion, authentication)")
    public void eliminarLeccion(@PathVariable Long idEstudioBiblico, @PathVariable Long idLeccion) {
        this.manejadorEliminarLeccion.ejecutar(idEstudioBiblico, idLeccion);
    }
}