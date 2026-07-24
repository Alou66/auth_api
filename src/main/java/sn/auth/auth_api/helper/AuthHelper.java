package sn.auth.auth_api.helper;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import sn.auth.auth_api.client.BanqueClient;
import sn.auth.auth_api.client.dto.AuthenticateRequest;
import sn.auth.auth_api.client.dto.CompteResponse;
import sn.auth.auth_api.dto.ApiResponse;
import sn.auth.auth_api.dto.auth.LoginRequest;
import sn.auth.auth_api.dto.auth.LoginResponse;
import sn.auth.auth_api.dto.auth.OtpRequest;
import sn.auth.auth_api.dto.auth.OtpResponse;
import sn.auth.auth_api.dto.auth.VerifyOtpRequest;
import sn.auth.auth_api.exception.BadRequestException;
import sn.auth.auth_api.model.OtpCode;
import sn.auth.auth_api.security.JwtService;
import sn.auth.auth_api.service.OtpService;

@Component
@RequiredArgsConstructor
public class AuthHelper {

    private final OtpService otpService;
    private final JwtService jwtService;
    private final BanqueClient banqueClient;

    public OtpResponse handleSendOtp(OtpRequest request) {
        OtpCode otpCode = otpService.sendOtp(request.getTelephone());

        return OtpResponse.builder()
                .message("Code OTP envoyé au " + request.getTelephone())
                .expiresAt(otpCode.getExpiresAt())
                .build();
    }

    public OtpResponse handleVerifyOtp(VerifyOtpRequest request) {
        OtpCode otpCode = otpService.verifyOtp(request.getTelephone(), request.getOtp());

        return OtpResponse.builder()
                .message("OTP vérifié avec succès")
                .expiresAt(otpCode.getExpiresAt())
                .build();
    }

    public LoginResponse handleLogin(LoginRequest request) {
        CompteResponse compte = authenticateWithBanque(request.getTelephone(), request.getPin());

        if (!compte.isActif()) {
            throw new BadRequestException("Ce compte est désactivé");
        }

        String token = jwtService.generateToken(compte.getTelephone(), compte.getRole());

        return LoginResponse.builder()
                .token(token)
                .telephone(compte.getTelephone())
                .nom(compte.getNom())
                .prenom(compte.getPrenom())
                .role(compte.getRole())
                .tokenExpiresAt(jwtService.getExpirationDateTime())
                .build();
    }

    public boolean handleCheckOtp(String telephone) {
        return otpService.isOtpValid(telephone);
    }

    public boolean handleValidateToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false;
        }
        return jwtService.isTokenValid(authHeader.substring(7));
    }

    private CompteResponse authenticateWithBanque(String telephone, String pin) {
        try {
            ApiResponse<CompteResponse> response = banqueClient.authenticate(
                    new AuthenticateRequest(telephone, pin));

            if (!response.isSuccess() || response.getData() == null) {
                throw new BadRequestException("Numéro de téléphone ou PIN incorrect");
            }

            return response.getData();

        } catch (FeignException.Unauthorized | FeignException.BadRequest e) {
            throw new BadRequestException("Numéro de téléphone ou PIN incorrect");
        } catch (FeignException e) {
            throw new BadRequestException("Service bancaire temporairement indisponible");
        }
    }
}
