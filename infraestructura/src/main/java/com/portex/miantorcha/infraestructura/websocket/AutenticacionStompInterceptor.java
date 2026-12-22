package com.portex.miantorcha.infraestructura.websocket;

import com.portex.compartido.infraestructura.seguridad.FiltroIntrospeccionJwt;
import com.portex.compartido.infraestructura.seguridad.ResultadoIntrospeccion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.security.Principal;
import java.util.List;
import java.util.Locale;

@Component
public class AutenticacionStompInterceptor implements ChannelInterceptor {

    private static final String AUTHORIZATION = "Authorization";
    private static final Logger LOGGER = LoggerFactory.getLogger(AutenticacionStompInterceptor.class);
    private final FiltroIntrospeccionJwt filtroIntrospeccionJwt;

    public AutenticacionStompInterceptor(FiltroIntrospeccionJwt filtroIntrospeccionJwt) {
        this.filtroIntrospeccionJwt = filtroIntrospeccionJwt;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authorization = accessor.getFirstNativeHeader(AUTHORIZATION);
            if (authorization == null || !authorization.startsWith("Bearer ")
                    || authorization.substring("Bearer ".length()).trim().isEmpty()) {
                throw new IllegalArgumentException("La conexión WebSocket requiere un token JWT válido");
            }

            ResultadoIntrospeccion resultado;
            try {
                resultado = filtroIntrospeccionJwt.introspectar(authorization);
            } catch (RestClientException exception) {
                throw new IllegalArgumentException(
                        "No fue posible validar el token con el servicio de usuarios",
                        exception
                );
            }

            if (resultado == null || !resultado.active() || resultado.usuario() == null) {
                throw new IllegalArgumentException("La conexión WebSocket requiere un token JWT válido");
            }

            List<SimpleGrantedAuthority> authorities = (resultado.roles() == null
                    ? List.<String>of()
                    : resultado.roles()).stream()
                    .filter(rol -> rol != null && !rol.isBlank())
                    .map(rol -> rol.toUpperCase(Locale.ROOT).replace("ROLE_", ""))
                    .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol))
                    .distinct()
                    .toList();
            accessor.setUser(new UsernamePasswordAuthenticationToken(
                    resultado.usuario(),
                    null,
                    authorities
            ));
            LOGGER.info("STOMP CONNECT autenticado: longitudPrincipal={}", resultado.usuario().length());
            return message;
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            Principal principal = accessor.getUser();
            LOGGER.info("STOMP SUBSCRIBE: destino={}, principalPresente={}, longitudPrincipal={}",
                    accessor.getDestination(), principal != null,
                    principal == null ? 0 : principal.getName().length());
        }

        return message;
    }

}
