package com.portex.miantorcha.dominio.servicio.actividad;

import com.portex.miantorcha.dominio.modelo.AntorchaActualizada;
import com.portex.miantorcha.dominio.modelo.dto.DtoActividad;
import com.portex.miantorcha.dominio.modelo.dto.DtoAntorcha;
import com.portex.miantorcha.dominio.modelo.dto.DtoProgresoAntorcha;
import com.portex.miantorcha.dominio.modelo.entidad.Actividad;
import com.portex.miantorcha.dominio.modelo.entidad.EstadoActividad;
import com.portex.miantorcha.dominio.modelo.fabrica.FabricaAntorcha;
import com.portex.miantorcha.dominio.puerto.dao.DaoActividad;
import com.portex.miantorcha.dominio.puerto.dao.DaoAntorcha;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioActividad;
import com.portex.miantorcha.dominio.puerto.repositorio.RepositorioHistoricoPuntos;
import com.portex.miantorcha.dominio.servicio.antorcha.ServicioActualizarAntorcha;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServicioGestionarActividadTest {

    private static final String ID_USUARIO = "usuario-1";

    private DaoActividad daoActividad;
    private DaoAntorcha daoAntorcha;
    private RepositorioActividad repositorioActividad;
    private RepositorioHistoricoPuntos repositorioHistoricoPuntos;
    private ServicioActualizarAntorcha servicioActualizarAntorcha;
    private ServicioGestionarActividad servicio;

    @BeforeEach
    void setUp() {
        daoActividad = mock(DaoActividad.class);
        daoAntorcha = mock(DaoAntorcha.class);
        repositorioActividad = mock(RepositorioActividad.class);
        repositorioHistoricoPuntos = mock(RepositorioHistoricoPuntos.class);
        servicioActualizarAntorcha = mock(ServicioActualizarAntorcha.class);
        servicio = new ServicioGestionarActividad(daoActividad, daoAntorcha, repositorioActividad,
                repositorioHistoricoPuntos, servicioActualizarAntorcha, new FabricaAntorcha());
        when(daoAntorcha.consultarPorUsuarioId(ID_USUARIO))
                .thenReturn(new DtoAntorcha(1L, 0, ID_USUARIO));
        when(daoAntorcha.consultarProgresoAntorcha(ID_USUARIO))
                .thenReturn(new DtoProgresoAntorcha(0, 0, 0, 100));
    }

    @Test
    void alCompletarActividadAcumulaSusPuntosEnElHistorico() {
        Long idActividad = 7L;
        when(daoActividad.consultarPorId(idActividad)).thenReturn(actividadDto(
                idActividad, EstadoActividad.POR_HACER, LocalDate.now()));
        when(repositorioHistoricoPuntos.registrar(ID_USUARIO, "ACTIVIDAD_HECHA",
                idActividad.toString(), 6, 0)).thenReturn(true);

        servicio.cambiarEstado(actividad(idActividad, EstadoActividad.HECHO, LocalDate.now(), 6));

        verify(repositorioHistoricoPuntos).registrar(ID_USUARIO, "ACTIVIDAD_HECHA",
                idActividad.toString(), 6, 0);
        verify(servicioActualizarAntorcha).ejecutar(any());
    }

    @Test
    void marcaLaNotificacionAlCruzarElPuntoMedioDelNivel() {
        Long idActividad = 9L;
        when(daoActividad.consultarPorId(idActividad)).thenReturn(actividadDto(
                idActividad, EstadoActividad.POR_HACER, LocalDate.now()));
        when(repositorioHistoricoPuntos.registrar(ID_USUARIO, "ACTIVIDAD_HECHA",
                idActividad.toString(), 1, 0)).thenReturn(true);
        when(daoAntorcha.consultarProgresoAntorcha(ID_USUARIO))
                .thenReturn(new DtoProgresoAntorcha(50, 0, 0, 100, 49));

        servicio.cambiarEstado(actividad(idActividad, EstadoActividad.HECHO, LocalDate.now(), 1));

        verify(servicioActualizarAntorcha).ejecutar(argThat(
                (AntorchaActualizada actualizacion) -> actualizacion.isMitadNivelAlcanzada()));
    }

    @Test
    void noMarcaLaNotificacionSiElPuntoMedioYaSeHabiaAlcanzado() {
        Long idActividad = 10L;
        when(daoActividad.consultarPorId(idActividad)).thenReturn(actividadDto(
                idActividad, EstadoActividad.POR_HACER, LocalDate.now()));
        when(repositorioHistoricoPuntos.registrar(ID_USUARIO, "ACTIVIDAD_HECHA",
                idActividad.toString(), 1, 0)).thenReturn(true);
        when(daoAntorcha.consultarProgresoAntorcha(ID_USUARIO))
                .thenReturn(new DtoProgresoAntorcha(56, 0, 0, 100, 50));

        servicio.cambiarEstado(actividad(idActividad, EstadoActividad.HECHO, LocalDate.now(), 1));

        verify(servicioActualizarAntorcha).ejecutar(argThat(
                (AntorchaActualizada actualizacion) -> !actualizacion.isMitadNivelAlcanzada()));
    }

    @Test
    void permiteActualizarActividadHechaSiInformaIglesiaYAgregaObservaciones() {
        Long idActividad = 11L;
        when(daoActividad.consultarPorId(idActividad)).thenReturn(actividadDto(
                idActividad, EstadoActividad.HECHO, LocalDate.now()));
        Actividad actividad = new Actividad(idActividad, ID_USUARIO, 1L, "OTRO", "icono",
                "Otro", EstadoActividad.HECHO, LocalDate.now(), true, "Compartido en iglesia", 1);

        servicio.actualizarHecha(actividad);

        verify(repositorioActividad).actualizar(actividad);
        verify(daoActividad, never()).contarNoHechasPorUsuarioYFecha(anyString(), any());
        verify(repositorioHistoricoPuntos, never()).registrar(
                anyString(), anyString(), anyString(), anyInt(), anyInt());
    }

    @Test
    void permiteCrearLaQuintaActividadDelDia() {
        LocalDate fecha = LocalDate.now();
        when(daoActividad.contarNoHechasPorUsuarioYFecha(ID_USUARIO, fecha)).thenReturn(4);
        Actividad actividad = actividad(null, EstadoActividad.EN_PROCESO, fecha, 1);

        servicio.crear(actividad);

        verify(repositorioActividad).crear(actividad);
    }

    @Test
    void rechazaCrearUnaSextaActividadEnElMismoDia() {
        LocalDate fecha = LocalDate.now();
        when(daoActividad.contarNoHechasPorUsuarioYFecha(ID_USUARIO, fecha)).thenReturn(5);
        Actividad actividad = actividad(null, EstadoActividad.EN_PROCESO, fecha, 1);

        assertThrows(IllegalArgumentException.class, () -> servicio.crear(actividad));

        verify(repositorioActividad, never()).crear(any());
    }

    @Test
    void permiteCrearActividadHechaSinConsumirElLimiteDiario() {
        LocalDate fecha = LocalDate.now();
        when(daoActividad.contarNoHechasPorUsuarioYFecha(ID_USUARIO, fecha)).thenReturn(5);
        Actividad actividad = actividad(null, EstadoActividad.HECHO, fecha, 1);

        servicio.crear(actividad);

        verify(repositorioActividad).crear(actividad);
        verify(daoActividad, never()).contarNoHechasPorUsuarioYFecha(anyString(), any());
    }

    @Test
    void alActualizarNoCuentaLaActividadActualDentroDelLimiteDiario() {
        Long idActividad = 15L;
        LocalDate fecha = LocalDate.now();
        when(daoActividad.consultarPorId(idActividad)).thenReturn(actividadDto(
                idActividad, EstadoActividad.POR_HACER, fecha));
        when(daoActividad.contarNoHechasPorUsuarioYFecha(ID_USUARIO, fecha)).thenReturn(5);
        Actividad actividad = actividad(idActividad, EstadoActividad.EN_PROCESO, fecha, 1);

        servicio.actualizar(actividad);

        verify(repositorioActividad).actualizar(actividad);
    }

    @Test
    void rechazaActualizarSiLaFechaDestinoYaTieneCincoActividades() {
        Long idActividad = 16L;
        LocalDate fechaActual = LocalDate.now().minusDays(1);
        LocalDate fechaDestino = LocalDate.now();
        when(daoActividad.consultarPorId(idActividad)).thenReturn(actividadDto(
                idActividad, EstadoActividad.POR_HACER, fechaActual));
        when(daoActividad.contarNoHechasPorUsuarioYFecha(ID_USUARIO, fechaDestino)).thenReturn(5);
        Actividad actividad = actividad(idActividad, EstadoActividad.EN_PROCESO, fechaDestino, 1);

        assertThrows(IllegalArgumentException.class, () -> servicio.actualizar(actividad));

        verify(repositorioActividad, never()).actualizar(any());
    }

    @Test
    void elEndpointRegularSigueRechazandoActualizarActividadHecha() {
        Long idActividad = 12L;
        when(daoActividad.consultarPorId(idActividad)).thenReturn(actividadDto(
                idActividad, EstadoActividad.HECHO, LocalDate.now()));
        Actividad actividad = new Actividad(idActividad, ID_USUARIO, 1L, "OTRO", "icono",
                "Otro", EstadoActividad.HECHO, LocalDate.now(), true, "Observación", 1);

        assertThrows(IllegalArgumentException.class, () -> servicio.actualizar(actividad));

        verify(repositorioActividad, never()).actualizar(any());
    }

    @Test
    void rechazaActualizarActividadHechaSinInformarIglesia() {
        Long idActividad = 13L;
        when(daoActividad.consultarPorId(idActividad)).thenReturn(actividadDto(
                idActividad, EstadoActividad.HECHO, LocalDate.now()));
        Actividad actividad = new Actividad(idActividad, ID_USUARIO, 1L, "OTRO", "icono",
                "Otro", EstadoActividad.HECHO, LocalDate.now(), false, "Observación", 1);

        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarHecha(actividad));

        verify(repositorioActividad, never()).actualizar(any());
    }

    @Test
    void rechazaActualizarActividadQueNoEstaHechaPorElEndpointEspecializado() {
        Long idActividad = 14L;
        when(daoActividad.consultarPorId(idActividad)).thenReturn(actividadDto(
                idActividad, EstadoActividad.POR_HACER, LocalDate.now()));
        Actividad actividad = new Actividad(idActividad, ID_USUARIO, 1L, "OTRO", "icono",
                "Otro", EstadoActividad.HECHO, LocalDate.now(), true, "Observación", 1);

        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarHecha(actividad));

        verify(repositorioActividad, never()).actualizar(any());
    }

    @Test
    void penalizaUnaActividadVencidaConCuatroPuntos() {
        LocalDate hoy = LocalDate.now();
        when(daoActividad.consultarPendientesVencidas(hoy)).thenReturn(List.of(
                actividadDto(8L, EstadoActividad.POR_HACER, hoy.minusDays(1))));
        when(repositorioHistoricoPuntos.registrar(ID_USUARIO, "ACTIVIDAD_VENCIDA",
                "8", 0, 4)).thenReturn(true);

        servicio.procesarActividadesVencidas(hoy);

        verify(repositorioHistoricoPuntos).registrar(ID_USUARIO, "ACTIVIDAD_VENCIDA", "8", 0, 4);
        verify(servicioActualizarAntorcha).ejecutar(any());
    }

    @Test
    void evitaRecalcularSiLaPenalizacionYaEstabaRegistrada() {
        LocalDate hoy = LocalDate.now();
        when(daoActividad.consultarPendientesVencidas(hoy)).thenReturn(List.of(
                actividadDto(8L, EstadoActividad.POR_HACER, hoy.minusDays(1))));
        when(repositorioHistoricoPuntos.registrar(ID_USUARIO, "ACTIVIDAD_VENCIDA",
                "8", 0, 4)).thenReturn(false);

        servicio.procesarActividadesVencidas(hoy);

        verify(servicioActualizarAntorcha, never()).ejecutar(any());
    }

    @Test
    void penalizaDiezPuntosSiNoHuboActividadHechaEnLaSemana() {
        LocalDate finSemana = LocalDate.of(2026, 12, 5);
        when(daoAntorcha.consultarUsuariosSinActividadHecha(
                finSemana.minusDays(6), finSemana)).thenReturn(List.of(ID_USUARIO));
        when(repositorioHistoricoPuntos.registrar(ID_USUARIO, "INACTIVIDAD_SEMANAL",
                finSemana.toString(), 0, 10)).thenReturn(true);

        servicio.penalizarUsuariosSinActividad(finSemana.minusDays(6), finSemana);

        verify(repositorioHistoricoPuntos).registrar(ID_USUARIO, "INACTIVIDAD_SEMANAL",
                finSemana.toString(), 0, 10);
        verify(servicioActualizarAntorcha).ejecutar(any());
    }

    private DtoActividad actividadDto(Long id, EstadoActividad estado, LocalDate fecha) {
        return new DtoActividad(id, ID_USUARIO, 1L, "OTRO", "Otro", "icono", null, estado.getValor(),
                fecha, false, null);
    }

    private Actividad actividad(Long id, EstadoActividad estado, LocalDate fecha, int puntos) {
        return new Actividad(id, ID_USUARIO, 1L, "OTRO", "icono", "Otro", estado,
                fecha, false, null, puntos);
    }
}
