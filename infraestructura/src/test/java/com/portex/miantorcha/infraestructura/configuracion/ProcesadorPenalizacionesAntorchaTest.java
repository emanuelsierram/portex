package com.portex.miantorcha.infraestructura.configuracion;

import com.portex.miantorcha.dominio.servicio.actividad.ServicioGestionarActividad;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ProcesadorPenalizacionesAntorchaTest {

    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Bogota");

    @Test
    void procesaActividadesVencidasCadaDiaDespuesDeMedianocheEnBogota() throws NoSuchMethodException {
        ServicioGestionarActividad servicio = mock(ServicioGestionarActividad.class);
        ProcesadorPenalizacionesAntorcha procesador = new ProcesadorPenalizacionesAntorcha(servicio);

        procesador.penalizarActividadesVencidas();

        verify(servicio).procesarActividadesVencidas(LocalDate.now(ZONA_HORARIA));
        Scheduled programacion = ProcesadorPenalizacionesAntorcha.class
                .getMethod("penalizarActividadesVencidas").getAnnotation(Scheduled.class);
        assertEquals("0 5 0 * * *", programacion.cron());
        assertEquals("America/Bogota", programacion.zone());
    }

    @Test
    void procesaLaInactividadElSabadoALas2359ConLaSemanaCompleta() throws NoSuchMethodException {
        ServicioGestionarActividad servicio = mock(ServicioGestionarActividad.class);
        ProcesadorPenalizacionesAntorcha procesador = new ProcesadorPenalizacionesAntorcha(servicio);
        LocalDate finSemana = LocalDate.now(ZONA_HORARIA);

        procesador.penalizarInactividadSemanal();

        verify(servicio).penalizarUsuariosSinActividad(finSemana.minusDays(6), finSemana);
        Scheduled programacion = ProcesadorPenalizacionesAntorcha.class
                .getMethod("penalizarInactividadSemanal").getAnnotation(Scheduled.class);
        assertEquals("0 59 23 * * SAT", programacion.cron());
        assertEquals("America/Bogota", programacion.zone());
    }
}
