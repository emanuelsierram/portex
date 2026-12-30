package com.portex.miantorcha.infraestructura.adaptador.dao.actividad;

import com.portex.compartido.infraestructura.jbdc.CustomNamedParameterJdbcTemplate;
import com.portex.miantorcha.dominio.modelo.dto.DtoActividad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DaoActividadMysqlTest {

    private DaoActividadMysql dao;
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:actividades-vencidas;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplate.execute("CREATE SCHEMA IF NOT EXISTS mi_antorcha");
        jdbcTemplate.execute("DROP TABLE IF EXISTS mi_antorcha.actividades");
        jdbcTemplate.execute("DROP TABLE IF EXISTS mi_antorcha.tipos_actividad");
        jdbcTemplate.execute("CREATE TABLE mi_antorcha.tipos_actividad (" +
                "id BIGINT PRIMARY KEY, codigo VARCHAR(60), nombre VARCHAR(150), " +
                "puntos INT, icono VARCHAR(500), activo BOOLEAN)");
        jdbcTemplate.execute("CREATE TABLE mi_antorcha.actividades (" +
                "id BIGINT PRIMARY KEY, id_usuario VARCHAR(50), id_tipo_actividad BIGINT, " +
                "descripcion_otro VARCHAR(250), estado VARCHAR(20), fecha_realizacion DATE, " +
                "informar_obra BOOLEAN, observaciones VARCHAR(500), puntos INT)");
        jdbcTemplate.update("INSERT INTO mi_antorcha.tipos_actividad " +
                "VALUES (1, 'OTRO', 'Otra', 1, 'icono-otro', TRUE)");
        insertarActividad(1, "POR_HACER", LocalDate.now().minusDays(1));
        insertarActividad(2, "POR_HACER", LocalDate.now());
        insertarActividad(3, "HECHO", LocalDate.now().minusDays(1));
        insertarActividad(4, "EN_PROCESO", LocalDate.now().plusDays(1));
        insertarActividad(5, "HECHO", LocalDate.now());

        dao = new DaoActividadMysql(
                new CustomNamedParameterJdbcTemplate(new NamedParameterJdbcTemplate(dataSource)));
    }

    @Test
    void consultaSoloActividadesNoHechasConFechaYaVencida() {
        List<DtoActividad> vencidas = dao.consultarPendientesVencidas(LocalDate.now());

        assertEquals(1, vencidas.size());
        assertEquals(1L, vencidas.get(0).getId());
        assertEquals("icono-otro", vencidas.get(0).getIconoTipoActividad());
    }

    @Test
    void listaTipoActividadIncluyendoIcono() {
        assertEquals("icono-otro", dao.listarTiposActivos().get(0).getIcono());
    }

    @Test
    void cuentaActividadesPorUsuarioYFecha() {
        assertEquals(1, dao.contarNoHechasPorUsuarioYFecha("usuario-1", LocalDate.now()));
        assertEquals(1, dao.contarNoHechasPorUsuarioYFecha("usuario-1", LocalDate.now().minusDays(1)));
        assertEquals(0, dao.contarNoHechasPorUsuarioYFecha("usuario-2", LocalDate.now()));
    }

    private void insertarActividad(long id, String estado, LocalDate fecha) {
        jdbcTemplate.update("INSERT INTO mi_antorcha.actividades " +
                        "(id, id_usuario, id_tipo_actividad, estado, fecha_realizacion, informar_obra, puntos) " +
                        "VALUES (?, 'usuario-1', 1, ?, ?, FALSE, 1)",
                id, estado, fecha);
    }
}
