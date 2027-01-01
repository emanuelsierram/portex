package com.portex.miantorcha.dominio.servicio.evento;

import com.portex.compartido.dominio.excepcion.ExcepcionSinDatos;
import com.portex.miantorcha.dominio.modelo.dto.DtoEvento;
import com.portex.miantorcha.dominio.modelo.entidad.Evento;
import com.portex.miantorcha.dominio.puerto.dao.DaoEvento;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioEvento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServicioEventoTest {

    private DaoEvento daoEvento;
    private RepositorioEvento repositorioEvento;

    @BeforeEach
    void setUp() {
        daoEvento = Mockito.mock(DaoEvento.class);
        repositorioEvento = Mockito.mock(RepositorioEvento.class);
    }

    @Test
    void crearRechazaTipoActividadInexistente() {
        Evento evento = evento(null);
        when(daoEvento.existeTipoActividad(4L)).thenReturn(false);
        ServicioCrearEvento servicio = new ServicioCrearEvento(daoEvento, repositorioEvento);

        assertThrows(ExcepcionSinDatos.class, () -> servicio.ejecutar(evento));

        verify(repositorioEvento, never()).crear(evento);
    }

    @Test
    void crearPersisteEventoConTipoExistente() {
        Evento evento = evento(null);
        when(daoEvento.existeTipoActividad(4L)).thenReturn(true);
        ServicioCrearEvento servicio = new ServicioCrearEvento(daoEvento, repositorioEvento);

        servicio.ejecutar(evento);

        verify(repositorioEvento).crear(evento);
    }

    @Test
    void actualizarRechazaEventoInexistente() {
        Evento evento = evento(9L);
        when(daoEvento.consultarPorId(9L)).thenReturn(null);
        ServicioActualizarEvento servicio = new ServicioActualizarEvento(daoEvento, repositorioEvento);

        assertThrows(ExcepcionSinDatos.class, () -> servicio.ejecutar(evento));

        verify(repositorioEvento, never()).actualizar(evento);
    }

    @Test
    void eliminarRechazaEventoInexistente() {
        when(daoEvento.consultarPorId(9L)).thenReturn(null);
        ServicioEliminarEvento servicio = new ServicioEliminarEvento(daoEvento, repositorioEvento);

        assertThrows(ExcepcionSinDatos.class, () -> servicio.ejecutar(9L));

        verify(repositorioEvento, never()).eliminar(9L);
    }

    @Test
    void eventoRequiereUrlBanner() {
        assertThrows(IllegalArgumentException.class,
                () -> new Evento(null, " ", "https://example.test/actividad", 4L,
                        LocalDate.now(), null));
    }

    private Evento evento(Long id) {
        return new Evento(id, "https://example.test/banner",
                "https://example.test/actividad", 4L, LocalDate.now(), null);
    }
}
