package com.portex.miantorcha.infraestructura.configuracion;

import com.portex.miantorcha.dominio.servicio.actividad.ServicioGestionarActividad;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

@Component
public class ProcesadorPenalizacionesAntorcha {

    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Bogota");

    private final ServicioGestionarActividad servicioGestionarActividad;

    public ProcesadorPenalizacionesAntorcha(ServicioGestionarActividad servicioGestionarActividad) {
        this.servicioGestionarActividad = servicioGestionarActividad;
    }

    @Scheduled(cron = "0 5 0 * * *", zone = "America/Bogota")
    @Transactional
    public void penalizarActividadesVencidas() {
        servicioGestionarActividad.procesarActividadesVencidas(LocalDate.now(ZONA_HORARIA));
    }

    @Scheduled(cron = "0 59 23 * * SAT", zone = "America/Bogota")
    @Transactional
    public void penalizarInactividadSemanal() {
        LocalDate finSemana = LocalDate.now(ZONA_HORARIA);
        servicioGestionarActividad.penalizarUsuariosSinActividad(finSemana.minusDays(6), finSemana);
    }
}
