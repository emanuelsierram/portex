package com.portex.miantorcha.infraestructura.controlador.comando.miembro;

import com.portex.compartido.aplicacion.manejador.ManejadorComando;
import com.portex.miantorcha.dominio.modelo.dto.DtoMiembro;
import com.portex.miantorcha.dominio.puerto.dao.DaoMiembro;
import com.portex.miantorcha.dominio.servicio.miembro.ServicioEliminarMiembro;
import com.portex.miantorcha.infraestructura.adaptador.cliente.usuario.ClienteUsuario;
import org.springframework.stereotype.Component;

@Component
public class ManejadorEliminarMiembro implements ManejadorComando<Long> {

    private final ServicioEliminarMiembro servicioEliminarMiembro;
    private final DaoMiembro daoMiembro;
    private final ClienteUsuario clienteUsuario;

    public ManejadorEliminarMiembro(ServicioEliminarMiembro servicioEliminarMiembro,
                                    DaoMiembro daoMiembro,
                                    ClienteUsuario clienteUsuario) {
        this.servicioEliminarMiembro = servicioEliminarMiembro;
        this.daoMiembro = daoMiembro;
        this.clienteUsuario = clienteUsuario;
    }

    @Override
    public void ejecutar(Long idMiembro) {
        DtoMiembro miembro = this.daoMiembro.consultarPorId(idMiembro);
        if (miembro != null && miembro.getUsuarioId() != null) {
            this.clienteUsuario.desactivar(miembro.getUsuarioId());
        }
        this.servicioEliminarMiembro.ejecutar(idMiembro);
    }
}