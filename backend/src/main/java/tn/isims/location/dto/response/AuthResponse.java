package tn.isims.location.dto.response;

import java.util.Set;

public record AuthResponse(String accessToken, String refreshToken, String tokenType, long expiresIn,
                           Long userId, String username, Set<String> roles, Long clientId, Long agenceId) {
}
