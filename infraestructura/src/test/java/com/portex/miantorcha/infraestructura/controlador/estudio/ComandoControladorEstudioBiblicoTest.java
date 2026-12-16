package com.portex.miantorcha.infraestructura.controlador.estudio;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.portex.ApplicationMock;
import com.portex.compartido.aplicacion.ComandoRespuesta;
import com.portex.compartido.dominio.excepcion.ExcepcionValorObligatorio;
import com.portex.miantorcha.infraestructura.controlador.comando.estudio.ComandoControladorEstudioBiblico;
import com.portex.miantorcha.infraestructura.controlador.comando.estudio.ComandoEstudioBiblico;
import com.portex.miantorcha.infraestructura.controlador.comando.estudio.ComandoHistoricoLeccion;
import com.portex.miantorcha.infraestructura.controlador.comando.estudio.ManejadorActualizarEstudioBiblico;
import com.portex.miantorcha.infraestructura.controlador.comando.estudio.ManejadorEliminarEstudioBiblico;
import com.portex.miantorcha.infraestructura.controlador.comando.estudio.ManejadorRegistrarLeccion;
import com.portex.miantorcha.infraestructura.controlador.comando.estudio.ManejadorActualizarLeccion;
import com.portex.miantorcha.infraestructura.controlador.comando.estudio.ManejadorEliminarLeccion;
import com.portex.miantorcha.dominio.modelo.dto.DtoMiembro;
import com.portex.miantorcha.dominio.modelo.dto.DtoEstudioBiblico;
import com.portex.miantorcha.dominio.modelo.dto.DtoHistoricoLeccion;
import com.portex.miantorcha.dominio.puerto.dao.DaoEstudioBiblico;
import com.portex.miantorcha.dominio.puerto.dao.DaoMiembro;
import com.portex.miantorcha.testdatabuilder.ComandoEstudioBiblicoTestDataBuilder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.userdetails.User;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebMvcTest(ComandoControladorEstudioBiblico.class)
@ContextConfiguration(classes= ApplicationMock.class)
@ActiveProfiles("test")
public class ComandoControladorEstudioBiblicoTest {

    @Autowired
    private MockMvc mockMvc;

    // Registramos el módulo de JavaTime para que Jackson pueda serializar LocalDateTime sin errores
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private String tokenPrueba;
    private String tokenUsuarioPrueba;

    @MockBean
    private ManejadorActualizarEstudioBiblico manejadorActualizarEstudioBiblico;

    @MockBean
    private ManejadorEliminarEstudioBiblico manejadorEliminarEstudioBiblico;

    @MockBean
    private ManejadorRegistrarLeccion manejadorRegistrarLeccion;

    @MockBean
    private ManejadorActualizarLeccion manejadorActualizarLeccion;

    @MockBean
    private ManejadorEliminarLeccion manejadorEliminarLeccion;

    @MockBean
    private DaoMiembro daoMiembro;

    @MockBean
    private DaoEstudioBiblico daoEstudioBiblico;


    @BeforeEach
    public void setUp() {
        this.tokenPrueba = "token-prueba";
        this.tokenUsuarioPrueba = "token-usuario-prueba";
    }

    @Test
    void crearEstudioBiblicoExitoso() throws Exception {
        // Arrange
        ComandoEstudioBiblico comando = new ComandoEstudioBiblicoTestDataBuilder().build();
        DtoMiembro miembro = org.mockito.Mockito.mock(DtoMiembro.class);
        when(miembro.getId()).thenReturn(20L);
        when(daoMiembro.consultarPorUsuarioId(comando.getIdUsuarioAsignado())).thenReturn(miembro);

        // Act & Assert
        mockMvc.perform(post("/api/estudios-biblicos")
                        .header("Authorization", "Bearer " + this.tokenPrueba)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(comando)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(comando.getId()));
    }

    @Test
    void fallarAlCrearEstudioBiblicoSinDireccion() {
        // Arrange
        ComandoEstudioBiblico comando = new ComandoEstudioBiblicoTestDataBuilder()
                .conDireccionPersona(null)
                .build();

        // Act & Assert
        Exception excepcion = Assertions.assertThrows(Exception.class, () -> {
            mockMvc.perform(post("/api/estudios-biblicos")
                    .header("Authorization", "Bearer " + this.tokenPrueba)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(comando)));
        });

        Assertions.assertTrue(excepcion.getCause() instanceof ExcepcionValorObligatorio);
        Assertions.assertEquals("La dirección de la persona es obligatoria", excepcion.getCause().getMessage());
    }

    @Test
    void actualizarEstudioBiblicoExitoso() throws Exception {
        // Arrange
        Long idEstudio = 1L;
        DtoEstudioBiblico estudio = org.mockito.Mockito.mock(DtoEstudioBiblico.class);
        DtoMiembro miembro = org.mockito.Mockito.mock(DtoMiembro.class);
        when(estudio.getIdUsuarioAsignado()).thenReturn(20L);
        when(miembro.getId()).thenReturn(20L);
        when(daoEstudioBiblico.consultarPorId(idEstudio)).thenReturn(estudio);
        when(daoMiembro.consultarPorUsuarioId("admin")).thenReturn(miembro);
        ComandoEstudioBiblico comando = new ComandoEstudioBiblico();
        comando.setNombrePersona("Juan Pérez Modificado");
        comando.setDireccionPersona("Avenida Siempreviva 742");
        comando.setEstado("en curso");
        comando.setIdGrupo(1L);
        comando.setFrecuencia("Semanal");
        comando.setFechaInicializacion(LocalDate.of(2026, 10, 20));

        // Act & Assert
        mockMvc.perform(put("/api/estudios-biblicos/" + idEstudio)
                        .header("Authorization", "Bearer " + this.tokenPrueba)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(comando)))
                .andExpect(status().isOk());

        verify(manejadorActualizarEstudioBiblico, times(1)).ejecutar(any(ComandoEstudioBiblico.class), eq(idEstudio));
    }

    @Test
    void eliminarEstudioBiblicoExitoso() throws Exception {
        // Arrange
        Long idEstudio = 1L;
        DtoEstudioBiblico estudio = org.mockito.Mockito.mock(DtoEstudioBiblico.class);
        DtoMiembro miembro = org.mockito.Mockito.mock(DtoMiembro.class);
        when(estudio.getIdUsuarioAsignado()).thenReturn(20L);
        when(miembro.getId()).thenReturn(20L);
        when(daoEstudioBiblico.consultarPorId(idEstudio)).thenReturn(estudio);
        when(daoMiembro.consultarPorUsuarioId("admin")).thenReturn(miembro);

        // Act & Assert
        mockMvc.perform(delete("/api/estudios-biblicos/" + idEstudio)
                        .header("Authorization", "Bearer " + this.tokenPrueba)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(manejadorEliminarEstudioBiblico, times(1)).ejecutar(eq(idEstudio));
    }

    @Test
    void rechazarActualizarEstudioBiblicoDeOtroUsuario() throws Exception {
        Long idEstudio = 1L;
        DtoEstudioBiblico estudio = org.mockito.Mockito.mock(DtoEstudioBiblico.class);
        DtoMiembro miembro = org.mockito.Mockito.mock(DtoMiembro.class);
        when(estudio.getIdUsuarioAsignado()).thenReturn(20L);
        when(miembro.getId()).thenReturn(21L);
        when(daoEstudioBiblico.consultarPorId(idEstudio)).thenReturn(estudio);
        when(daoMiembro.consultarPorUsuarioId("usuario-1")).thenReturn(miembro);

        mockMvc.perform(put("/api/estudios-biblicos/" + idEstudio)
                        .header("Authorization", "Bearer " + this.tokenUsuarioPrueba)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ComandoEstudioBiblico())))
                .andExpect(status().isForbidden());

        verify(manejadorActualizarEstudioBiblico, times(0)).ejecutar(any(ComandoEstudioBiblico.class), eq(idEstudio));
    }

    @Test
    void rechazarEliminarEstudioBiblicoDeOtroUsuario() throws Exception {
        Long idEstudio = 1L;
        DtoEstudioBiblico estudio = org.mockito.Mockito.mock(DtoEstudioBiblico.class);
        DtoMiembro miembro = org.mockito.Mockito.mock(DtoMiembro.class);
        when(estudio.getIdUsuarioAsignado()).thenReturn(20L);
        when(miembro.getId()).thenReturn(21L);
        when(daoEstudioBiblico.consultarPorId(idEstudio)).thenReturn(estudio);
        when(daoMiembro.consultarPorUsuarioId("usuario-1")).thenReturn(miembro);

        mockMvc.perform(delete("/api/estudios-biblicos/" + idEstudio)
                        .header("Authorization", "Bearer " + this.tokenUsuarioPrueba)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());

        verify(manejadorEliminarEstudioBiblico, times(0)).ejecutar(eq(idEstudio));
    }

    @Test
    void registrarLeccionExitoso() throws Exception {
        // Arrange
        Long idEstudioAfectado = 15L;
        DtoEstudioBiblico estudio = org.mockito.Mockito.mock(DtoEstudioBiblico.class);
        DtoMiembro miembro = org.mockito.Mockito.mock(DtoMiembro.class);
        when(estudio.getIdUsuarioAsignado()).thenReturn(20L);
        when(miembro.getId()).thenReturn(20L);
        when(daoEstudioBiblico.consultarPorId(idEstudioAfectado)).thenReturn(estudio);
        when(daoMiembro.consultarPorUsuarioId("usuario-1")).thenReturn(miembro);
        ComandoHistoricoLeccion comando = new ComandoHistoricoLeccion();
        comando.setContadorSemana(1);
        comando.setIdEstudioBiblico(idEstudioAfectado);
        comando.setFechaEstudio(LocalDateTime.now());
        comando.setIdActividad(99L);
        comando.setObservacion("Repaso completado");

        // Simulamos que el manejador responde con el ID del estudio afectado
        when(manejadorRegistrarLeccion.ejecutar(any(ComandoHistoricoLeccion.class)))
                .thenReturn(new ComandoRespuesta<>(idEstudioAfectado));

        // Act & Assert
        mockMvc.perform(post("/api/estudios-biblicos/lecciones")
                        .header("Authorization", "Bearer " + this.tokenUsuarioPrueba)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(comando)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(idEstudioAfectado));

        verify(manejadorRegistrarLeccion, times(1)).ejecutar(
                org.mockito.ArgumentMatchers.argThat(comandoRecibido ->
                        "Repaso completado".equals(comandoRecibido.getObservacion()))
        );
    }

    @Test
    void rechazarRegistrarLeccionDeEstudioDeOtroUsuario() throws Exception {
        Long idEstudioAfectado = 15L;
        DtoEstudioBiblico estudio = org.mockito.Mockito.mock(DtoEstudioBiblico.class);
        DtoMiembro miembro = org.mockito.Mockito.mock(DtoMiembro.class);
        when(estudio.getIdUsuarioAsignado()).thenReturn(20L);
        when(miembro.getId()).thenReturn(21L);
        when(daoEstudioBiblico.consultarPorId(idEstudioAfectado)).thenReturn(estudio);
        when(daoMiembro.consultarPorUsuarioId("usuario-1")).thenReturn(miembro);

        ComandoHistoricoLeccion comando = new ComandoHistoricoLeccion();
        comando.setIdEstudioBiblico(idEstudioAfectado);

        mockMvc.perform(post("/api/estudios-biblicos/lecciones")
                .header("Authorization", "Bearer " + this.tokenUsuarioPrueba)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(comando)))
        .andExpect(status().isForbidden());

        verify(manejadorRegistrarLeccion, times(0)).ejecutar(any(ComandoHistoricoLeccion.class));
    }

    @Test
    void actualizarLeccionExitoso() throws Exception {
        Long idEstudio = 1L;
        Long idLeccion = 2L;
        DtoHistoricoLeccion leccion = new DtoHistoricoLeccion(
                idLeccion, 1, idEstudio, LocalDateTime.now(), 99L, "Observación anterior");
        DtoEstudioBiblico estudio = org.mockito.Mockito.mock(DtoEstudioBiblico.class);
        DtoMiembro miembro = org.mockito.Mockito.mock(DtoMiembro.class);
        when(daoEstudioBiblico.consultarLeccionPorId(idLeccion)).thenReturn(leccion);
        when(daoEstudioBiblico.consultarPorId(idEstudio)).thenReturn(estudio);
        when(estudio.getIdUsuarioAsignado()).thenReturn(20L);
        when(daoMiembro.consultarPorUsuarioId("usuario-1")).thenReturn(miembro);
        when(miembro.getId()).thenReturn(20L);

        ComandoHistoricoLeccion comando = new ComandoHistoricoLeccion();
        comando.setContadorSemana(2);
        comando.setFechaEstudio(LocalDateTime.now());
        comando.setIdActividad(100L);
        comando.setObservacion("Observación actualizada");

        mockMvc.perform(put("/api/estudios-biblicos/" + idEstudio + "/lecciones/" + idLeccion)
                        .header("Authorization", "Bearer " + this.tokenUsuarioPrueba)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(comando)))
                .andExpect(status().isOk());

        verify(manejadorActualizarLeccion).ejecutar(any(ComandoHistoricoLeccion.class), eq(idEstudio), eq(idLeccion));
    }

    @Test
    void eliminarLeccionExitoso() throws Exception {
        Long idEstudio = 1L;
        Long idLeccion = 2L;
        DtoHistoricoLeccion leccion = new DtoHistoricoLeccion(
                idLeccion, 1, idEstudio, LocalDateTime.now(), 99L, "Observación");
        DtoEstudioBiblico estudio = org.mockito.Mockito.mock(DtoEstudioBiblico.class);
        DtoMiembro miembro = org.mockito.Mockito.mock(DtoMiembro.class);
        when(daoEstudioBiblico.consultarLeccionPorId(idLeccion)).thenReturn(leccion);
        when(daoEstudioBiblico.consultarPorId(idEstudio)).thenReturn(estudio);
        when(estudio.getIdUsuarioAsignado()).thenReturn(20L);
        when(daoMiembro.consultarPorUsuarioId("usuario-1")).thenReturn(miembro);
        when(miembro.getId()).thenReturn(20L);

        mockMvc.perform(delete("/api/estudios-biblicos/" + idEstudio + "/lecciones/" + idLeccion)
                        .header("Authorization", "Bearer " + this.tokenUsuarioPrueba))
                .andExpect(status().isOk());

        verify(manejadorEliminarLeccion).ejecutar(idEstudio, idLeccion);
    }

    @Test
    void rechazarActualizarLeccionDeOtroEstudio() throws Exception {
        Long idEstudio = 1L;
        Long idLeccion = 2L;
        DtoHistoricoLeccion leccion = new DtoHistoricoLeccion(
                idLeccion, 1, 3L, LocalDateTime.now(), 99L, "Observación");
        when(daoEstudioBiblico.consultarLeccionPorId(idLeccion)).thenReturn(leccion);

        mockMvc.perform(put("/api/estudios-biblicos/" + idEstudio + "/lecciones/" + idLeccion)
                        .header("Authorization", "Bearer " + this.tokenUsuarioPrueba)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ComandoHistoricoLeccion())))
                .andExpect(status().isForbidden());

        verify(manejadorActualizarLeccion, times(0))
                .ejecutar(any(ComandoHistoricoLeccion.class), eq(idEstudio), eq(idLeccion));
    }

    @Test
    void rechazarEliminarLeccionDeOtroMiembro() throws Exception {
        Long idEstudio = 1L;
        Long idLeccion = 2L;
        DtoHistoricoLeccion leccion = new DtoHistoricoLeccion(
                idLeccion, 1, idEstudio, LocalDateTime.now(), 99L, "Observación");
        DtoEstudioBiblico estudio = org.mockito.Mockito.mock(DtoEstudioBiblico.class);
        DtoMiembro miembro = org.mockito.Mockito.mock(DtoMiembro.class);
        when(daoEstudioBiblico.consultarLeccionPorId(idLeccion)).thenReturn(leccion);
        when(daoEstudioBiblico.consultarPorId(idEstudio)).thenReturn(estudio);
        when(estudio.getIdUsuarioAsignado()).thenReturn(20L);
        when(daoMiembro.consultarPorUsuarioId("usuario-1")).thenReturn(miembro);
        when(miembro.getId()).thenReturn(21L);

        mockMvc.perform(delete("/api/estudios-biblicos/" + idEstudio + "/lecciones/" + idLeccion)
                        .header("Authorization", "Bearer " + this.tokenUsuarioPrueba))
                .andExpect(status().isForbidden());

        verify(manejadorEliminarLeccion, times(0)).ejecutar(idEstudio, idLeccion);
    }
}