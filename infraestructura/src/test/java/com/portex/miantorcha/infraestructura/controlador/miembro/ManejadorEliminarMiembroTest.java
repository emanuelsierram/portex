package com.portex.miantorcha.infraestructura.controlador.miembro;

import com.portex.miantorcha.dominio.modelo.dto.DtoMiembro;
import com.portex.miantorcha.dominio.puerto.dao.DaoMiembro;
import com.portex.miantorcha.dominio.servicio.miembro.ServicioEliminarMiembro;
import com.portex.miantorcha.infraestructura.adaptador.cliente.usuario.ClienteUsuario;
import com.portex.miantorcha.infraestructura.controlador.comando.miembro.ManejadorEliminarMiembro;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ManejadorEliminarMiembroTest {

    @Test
    void desactivaUsuarioAntesDeEliminarMiembro() {
        ServicioEliminarMiembro servicio = mock(ServicioEliminarMiembro.class);
        DaoMiembro daoMiembro = mock(DaoMiembro.class);
        ClienteUsuario clienteUsuario = mock(ClienteUsuario.class);
        when(daoMiembro.consultarPorId(10L)).thenReturn(miembro("usuario-1"));
        ManejadorEliminarMiembro manejador =
                new ManejadorEliminarMiembro(servicio, daoMiembro, clienteUsuario);

        manejador.ejecutar(10L);

        InOrder orden = inOrder(clienteUsuario, servicio);
        orden.verify(clienteUsuario).desactivar("usuario-1");
        orden.verify(servicio).ejecutar(10L);
    }

    @Test
    void eliminaMiembroSinDesactivarCuandoNoExiste() {
        ServicioEliminarMiembro servicio = mock(ServicioEliminarMiembro.class);
        DaoMiembro daoMiembro = mock(DaoMiembro.class);
        ClienteUsuario clienteUsuario = mock(ClienteUsuario.class);
        when(daoMiembro.consultarPorId(10L)).thenReturn(null);
        ManejadorEliminarMiembro manejador =
                new ManejadorEliminarMiembro(servicio, daoMiembro, clienteUsuario);

        manejador.ejecutar(10L);

        verifyNoInteractions(clienteUsuario);
        verify(servicio).ejecutar(10L);
    }

    private DtoMiembro miembro(String usuarioId) {
        return new DtoMiembro(10L, usuarioId, null, null, null, null, null,
                null, null, null, null);
    }
}
