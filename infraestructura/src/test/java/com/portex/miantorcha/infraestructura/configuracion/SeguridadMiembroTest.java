package com.portex.miantorcha.infraestructura.configuracion;

import com.portex.miantorcha.dominio.modelo.dto.DtoMiembro;
import com.portex.miantorcha.dominio.puerto.dao.DaoMiembro;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SeguridadMiembroTest {

    @Test
    void permiteGestionarAlMiembroAutenticado() {
        DaoMiembro daoMiembro = mock(DaoMiembro.class);
        when(daoMiembro.consultarPorId(10L)).thenReturn(miembro("usuario-1"));
        SeguridadMiembro seguridad = new SeguridadMiembro(daoMiembro);

        assertTrue(seguridad.puedeGestionarPorId(10L, autenticacion("usuario-1")));
    }

    @Test
    void permiteAlAdministradorGestionarMiembroAjeno() {
        DaoMiembro daoMiembro = mock(DaoMiembro.class);
        when(daoMiembro.consultarPorId(10L)).thenReturn(miembro("usuario-1"));
        SeguridadMiembro seguridad = new SeguridadMiembro(daoMiembro);
        Authentication autenticacion = new UsernamePasswordAuthenticationToken(
                "usuario-2", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        assertTrue(seguridad.puedeGestionarPorId(10L, autenticacion));
    }

    private DtoMiembro miembro(String usuarioId) {
        return new DtoMiembro(10L, usuarioId, null, null, null, null, null,
                null, null, null, null);
    }

    private Authentication autenticacion(String usuario) {
        return new UsernamePasswordAuthenticationToken(
                usuario, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
