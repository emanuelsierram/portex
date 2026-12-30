package com.portex.miantorcha.dominio.servicio.actividad;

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

import java.time.LocalDate;
import java.util.List;

public class ServicioGestionarActividad {

    private static final int MAX_ACTIVIDADES_POR_DIA = 5;
    private static final int PORCENTAJE_PROGRESO_MINIMO = 0;
    private static final int PORCENTAJE_PROGRESO_MAXIMO = 100;
    private static final int PUNTOS_POR_ACTIVIDAD_VENCIDA = 4;
    private static final int PUNTOS_POR_INACTIVIDAD_SEMANAL = 10;
    private static final String EVENTO_ACTIVIDAD_HECHA = "ACTIVIDAD_HECHA";
    private static final String EVENTO_ACTIVIDAD_VENCIDA = "ACTIVIDAD_VENCIDA";
    private static final String EVENTO_INACTIVIDAD_SEMANAL = "INACTIVIDAD_SEMANAL";

    private final DaoActividad daoActividad;
    private final DaoAntorcha daoAntorcha;
    private final RepositorioActividad repositorioActividad;
    private final RepositorioHistoricoPuntos repositorioHistoricoPuntos;
    private final ServicioActualizarAntorcha servicioActualizarAntorcha;
    private final FabricaAntorcha fabricaAntorcha;

    public ServicioGestionarActividad(DaoActividad daoActividad, DaoAntorcha daoAntorcha,
                                      RepositorioActividad repositorioActividad,
                                      RepositorioHistoricoPuntos repositorioHistoricoPuntos,
                                      ServicioActualizarAntorcha servicioActualizarAntorcha,
                                      FabricaAntorcha fabricaAntorcha) {
        this.daoActividad = daoActividad;
        this.daoAntorcha = daoAntorcha;
        this.repositorioActividad = repositorioActividad;
        this.repositorioHistoricoPuntos = repositorioHistoricoPuntos;
        this.servicioActualizarAntorcha = servicioActualizarAntorcha;
        this.fabricaAntorcha = fabricaAntorcha;
    }

    public Long crear(Actividad actividad) {
        validarMaximoActividadesDelDia(actividad, null);
        return repositorioActividad.crear(actividad);
    }

    public void actualizar(Actividad actividad) {
        DtoActividad actual = actividadPropia(actividad.getId(), actividad.getIdUsuario());
        if (EstadoActividad.HECHO.getValor().equals(actual.getEstado())) {
            throw new IllegalArgumentException("Una actividad HECHA no se puede editar");
        }
        validarMaximoActividadesDelDia(actividad, actual);
        boolean puntosActualizados = aplicarPenalizacionPorVencimiento(actual.getIdUsuario(), actual.getId(),
                actual.getFechaRealizacion(), LocalDate.now());
        repositorioActividad.actualizar(actividad);
        if (puntosActualizados) {
            recalcularAntorcha(actividad.getIdUsuario());
        }
    }

    public void actualizarHecha(Actividad actividad) {
        DtoActividad actual = actividadPropia(actividad.getId(), actividad.getIdUsuario());
        if (!EstadoActividad.HECHO.getValor().equals(actual.getEstado())) {
            throw new IllegalArgumentException("Este endpoint solo permite actualizar actividades HECHAS");
        }
        if (!Boolean.TRUE.equals(actividad.getInformarObra())
                || actividad.getObservaciones() == null
                || actividad.getObservaciones().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Para actualizar una actividad HECHA debe informar a la iglesia y agregar observaciones");
        }
        validarMaximoActividadesDelDia(actividad, actual);
        repositorioActividad.actualizar(actividad);
    }

    public void cambiarEstado(Actividad actividad) {
        DtoActividad actual = actividadPropia(actividad.getId(), actividad.getIdUsuario());
        EstadoActividad nuevoEstado = actividad.getEstado();
        EstadoActividad estadoActual = EstadoActividad.desdeValor(actual.getEstado());
        if (estadoActual == EstadoActividad.HECHO) {
            if (nuevoEstado == EstadoActividad.HECHO) {
                return;
            }
            throw new IllegalArgumentException("Una actividad HECHA no puede cambiar de estado");
        }
        repositorioActividad.actualizar(actividad);
        boolean puntosActualizados = aplicarPenalizacionPorVencimiento(
                actividad.getIdUsuario(), actividad.getId(), actual.getFechaRealizacion(), LocalDate.now());
        if (nuevoEstado == EstadoActividad.HECHO) {
            puntosActualizados |= repositorioHistoricoPuntos.registrar(actividad.getIdUsuario(),
                    EVENTO_ACTIVIDAD_HECHA, actividad.getId().toString(), actividad.getPuntos(), 0);
        }
        if (puntosActualizados) {
            recalcularAntorcha(actividad.getIdUsuario());
        }
    }

    public void eliminar(Actividad actividad) {
        DtoActividad actual = actividadPropia(actividad.getId(), actividad.getIdUsuario());
        boolean puntosActualizados = !EstadoActividad.HECHO.getValor().equals(actual.getEstado())
                && aplicarPenalizacionPorVencimiento(actual.getIdUsuario(), actual.getId(),
                actual.getFechaRealizacion(), LocalDate.now());
        repositorioActividad.eliminar(actividad.getId());
        if (puntosActualizados) {
            recalcularAntorcha(actividad.getIdUsuario());
        }
    }

    public void procesarActividadesVencidas(LocalDate fechaActual) {
        List<DtoActividad> actividadesVencidas = daoActividad.consultarPendientesVencidas(fechaActual);
        for (DtoActividad actividad : actividadesVencidas) {
            if (aplicarPenalizacionPorVencimiento(actividad.getIdUsuario(), actividad.getId(),
                    actividad.getFechaRealizacion(), fechaActual)) {
                recalcularAntorcha(actividad.getIdUsuario());
            }
        }
    }

    public void penalizarUsuariosSinActividad(LocalDate fechaInicio, LocalDate fechaFin) {
        for (String idUsuario : daoAntorcha.consultarUsuariosSinActividadHecha(fechaInicio, fechaFin)) {
            if (repositorioHistoricoPuntos.registrar(idUsuario, EVENTO_INACTIVIDAD_SEMANAL,
                    fechaFin.toString(), 0, PUNTOS_POR_INACTIVIDAD_SEMANAL)) {
                recalcularAntorcha(idUsuario);
            }
        }
    }

    private boolean aplicarPenalizacionPorVencimiento(String idUsuario, Long idActividad,
                                                       LocalDate fechaRealizacion, LocalDate fechaActual) {
        if (!fechaRealizacion.isBefore(fechaActual)) {
            return false;
        }
        return repositorioHistoricoPuntos.registrar(idUsuario, EVENTO_ACTIVIDAD_VENCIDA,
                idActividad.toString(), 0, PUNTOS_POR_ACTIVIDAD_VENCIDA);
    }

    private void validarMaximoActividadesDelDia(Actividad actividad, DtoActividad actual) {
        if (actividad.getEstado() == EstadoActividad.HECHO) {
            return;
        }
        int cantidad = daoActividad.contarNoHechasPorUsuarioYFecha(
                actividad.getIdUsuario(), actividad.getFechaRealizacion());
        if (actual != null
                && !EstadoActividad.HECHO.getValor().equals(actual.getEstado())
                && actividad.getFechaRealizacion().equals(actual.getFechaRealizacion())) {
            cantidad--;
        }
        if (cantidad >= MAX_ACTIVIDADES_POR_DIA) {
            throw new IllegalArgumentException("No se pueden tener más de 5 actividades en un día");
        }
    }

    private void recalcularAntorcha(String idUsuario) {
        DtoAntorcha antorcha = daoAntorcha.consultarPorUsuarioId(idUsuario);
        if (antorcha == null) {
            throw new IllegalStateException("El usuario no tiene una antorcha");
        }
        DtoProgresoAntorcha progresoAntorcha = daoAntorcha.consultarProgresoAntorcha(idUsuario);
        int total = progresoAntorcha.getTotalPuntos();
        int nivel = progresoAntorcha.getNivel();
        Integer siguiente = progresoAntorcha.getPuntosSiguienteNivel();
        int progreso = siguiente == null ? PORCENTAJE_PROGRESO_MAXIMO
                : Math.min(PORCENTAJE_PROGRESO_MAXIMO,
                Math.max(PORCENTAJE_PROGRESO_MINIMO, (total - progresoAntorcha.getPuntosMinimosNivel())
                        * PORCENTAJE_PROGRESO_MAXIMO
                / (siguiente - progresoAntorcha.getPuntosMinimosNivel())));
        boolean mitadNivelAlcanzada = false;
        if (siguiente != null) {
            int puntosMitadNivel = progresoAntorcha.getPuntosMinimosNivel()
                    + (siguiente - progresoAntorcha.getPuntosMinimosNivel()) / 2;
            mitadNivelAlcanzada = progresoAntorcha.getPuntosAnteriores() < puntosMitadNivel
                    && total >= puntosMitadNivel;
        }
        servicioActualizarAntorcha.ejecutar(fabricaAntorcha.crearActualizacion(
                antorcha, nivel, total, progreso, siguiente, mitadNivelAlcanzada));
    }

    private DtoActividad actividadPropia(Long id, String idUsuario) {
        DtoActividad actividad = daoActividad.consultarPorId(id);
        if (actividad == null || !idUsuario.equals(actividad.getIdUsuario())) {
            throw new IllegalArgumentException("La actividad no existe para el usuario autenticado");
        }
        return actividad;
    }

}
