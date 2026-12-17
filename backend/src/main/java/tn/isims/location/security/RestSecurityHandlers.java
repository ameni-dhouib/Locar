package tn.isims.location.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tn.isims.location.exception.ApiError;

import java.io.IOException;
import java.time.LocalDateTime;

/** Réponses JSON homogènes pour 401 (non authentifié / jeton expiré) et 403 (accès refusé). */
@Component
@RequiredArgsConstructor
public class RestSecurityHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {
    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException ex) throws IOException {
        Object jwtError = req.getAttribute("jwt_error");
        write(res, HttpStatus.UNAUTHORIZED, jwtError != null ? "TOKEN_INVALIDE" : "NON_AUTHENTIFIE",
                jwtError != null ? "Jeton invalide ou expiré" : "Authentification requise", req.getRequestURI());
    }

    @Override
    public void handle(HttpServletRequest req, HttpServletResponse res, AccessDeniedException ex) throws IOException {
        write(res, HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Accès refusé à cette ressource", req.getRequestURI());
    }

    private void write(HttpServletResponse res, HttpStatus status, String code, String msg, String path) throws IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(res.getOutputStream(),
                new ApiError(LocalDateTime.now(), status.value(), status.getReasonPhrase(), code, msg, path, null));
    }
}
