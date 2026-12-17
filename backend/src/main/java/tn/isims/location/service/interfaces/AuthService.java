package tn.isims.location.service.interfaces;

import tn.isims.location.dto.request.LoginRequest;
import tn.isims.location.dto.request.RefreshTokenRequest;
import tn.isims.location.dto.request.RegisterRequest;
import tn.isims.location.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshTokenRequest request);
}
