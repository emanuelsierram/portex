package com.portex.miantorcha.dominio.modelo.servicio;

import com.portex.compartido.dominio.excepcion.ExcepcionSinDatos;
import com.portex.miantorcha.dominio.modelo.dto.DtoHistoricoLeccion;
import com.portex.miantorcha.dominio.modelo.entidad.HistoricoLeccion;
import com.portex.miantorcha.dominio.puerto.dao.DaoEstudioBiblico;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioEstudioBiblico;
import com.portex.miantorcha.dominio.servicio.estudio.ServicioActualizarLeccionEstudio;
import com.portex.miantorcha.dominio.servicio.estudio.ServicioEliminarLeccionEstudio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ServicioGestionarLeccionEstudioTest {

    private RepositorioEstudioBiblico repositorio;
    private DaoEstudioBiblico dao;
    private ServicioActualizarLeccionEstudio servicioActualizar;
    private ServicioEliminarLeccionEstudio servicioEliminar;

    @BeforeEach
    void setUp() {
        repositorio = mock(RepositorioEstudioBiblico.class);
        dao = mock(DaoEstudioBiblico.class);
        servicioActualizar = new ServicioActualizarLeccionEstudio(repositorio, dao);
        servicioEliminar = new ServicioEliminarLeccionEstudio(repositorio, dao);
    }

    @Test
    void actualizaLeccionDelEstudioIndicado() {
        HistoricoLeccion leccion = nuevaLeccion(7L, 3L);
        when(dao.consultarLeccionPorId(7L)).thenReturn(dtoLeccion(7L, 3L));

        servicioActualizar.ejecutar(leccion);

        verify(repositorio).actualizarLeccion(leccion);
    }

    @Test
    void noActualizaLeccionDeOtroEstudio() {
        HistoricoLeccion leccion = nuevaLeccion(7L, 3L);
        when(dao.consultarLeccionPorId(7L)).thenReturn(dtoLeccion(7L, 4L));

        assertThrows(ExcepcionSinDatos.class, () -> servicioActualizar.ejecutar(leccion));

        verify(repositorio, never()).actualizarLeccion(any());
    }

    @Test
    void eliminaLeccionDelEstudioIndicado() {
        when(dao.consultarLeccionPorId(7L)).thenReturn(dtoLeccion(7L, 3L));
        when(dao.contarLeccionesPorEstudio(3L)).thenReturn(2);

        servicioEliminar.ejecutar(3L, 7L);

        InOrder orden = inOrder(repositorio);
        orden.verify(repositorio).eliminarLeccion(7L);
        orden.verify(repositorio).actualizarContadorLecciones(3L, 2);
    }

    @Test
    void reiniciaElContadorCuandoEliminaLaUltimaLeccion() {
        when(dao.consultarLeccionPorId(7L)).thenReturn(dtoLeccion(7L, 3L));
        when(dao.contarLeccionesPorEstudio(3L)).thenReturn(0);

        servicioEliminar.ejecutar(3L, 7L);

        verify(repositorio).actualizarContadorLecciones(3L, 0);
    }

    @Test
    void noEliminaLeccionDeOtroEstudio() {
        when(dao.consultarLeccionPorId(7L)).thenReturn(dtoLeccion(7L, 4L));

        assertThrows(ExcepcionSinDatos.class, () -> servicioEliminar.ejecutar(3L, 7L));

        verify(repositorio, never()).eliminarLeccion(anyLong());
        verify(repositorio, never()).actualizarContadorLecciones(anyLong(), anyInt());
    }

    private HistoricoLeccion nuevaLeccion(Long idLeccion, Long idEstudioBiblico) {
        return new HistoricoLeccion(idLeccion, 1, idEstudioBiblico, LocalDateTime.now(), 9L, "observación");
    }

    private DtoHistoricoLeccion dtoLeccion(Long idLeccion, Long idEstudioBiblico) {
        return new DtoHistoricoLeccion(idLeccion, 1, idEstudioBiblico, LocalDateTime.now(), 9L, "observación");
    }
}
