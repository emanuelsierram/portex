package com.portex.miantorcha.infraestructura.websocket.listener;

import com.portex.miantorcha.infraestructura.websocket.dto.NotificacionAntorcha;
import com.portex.miantorcha.infraestructura.websocket.evento.EventoAntorchaActualizada;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ListenerAntorchaActualizada {

    private static final String DESTINO_ANTORCHA = "/queue/antorcha";
    private static final Logger LOGGER = LoggerFactory.getLogger(ListenerAntorchaActualizada.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final SimpUserRegistry userRegistry;

    public ListenerAntorchaActualizada(SimpMessagingTemplate messagingTemplate,
                                       SimpUserRegistry userRegistry) {
        this.messagingTemplate = messagingTemplate;
        this.userRegistry = userRegistry;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void manejar(EventoAntorchaActualizada evento) {
        boolean usuarioConectado = userRegistry.getUser(evento.getIdUsuario()) != null;
        LOGGER.info("Evento de antorcha tras commit: nivel={}, usuarioConectado={}, usuariosActivos={}",
                evento.getAntorcha().getNivel(), usuarioConectado, userRegistry.getUsers().size());
        messagingTemplate.convertAndSendToUser(
                evento.getIdUsuario(),
                DESTINO_ANTORCHA,
                new NotificacionAntorcha(evento.getAntorcha()));
        LOGGER.info("Notificación de antorcha enviada al broker: nivel={}",
                evento.getAntorcha().getNivel());
    }
}
