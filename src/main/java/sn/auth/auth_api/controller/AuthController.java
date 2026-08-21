package sn.auth.auth_api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.auth.auth_api.dto.ApiResponse;
import sn.auth.auth_api.dto.auth.LoginRequest;
import sn.auth.auth_api.dto.auth.LoginResponse;
import sn.auth.auth_api.dto.auth.OtpRequest;
import sn.auth.auth_api.dto.auth.OtpResponse;
import sn.auth.auth_api.dto.auth.VerifyOtpRequest;
import sn.auth.auth_api.helper.AuthHelper;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Endpoints OTP, Login et validation JWT")
public class AuthController {

    private final AuthHelper authHelper;

    @PostMapping("/send-otp")
    @Operation(summary = "Envoyer un OTP", description = "Génère un code OTP à 6 chiffres et l'enregistre en base")
    public ResponseEntity<ApiResponse<OtpResponse>> sendOtp(@Valid @RequestBody OtpRequest request) {
        OtpResponse response = authHelper.handleSendOtp(request);
        return ResponseEntity.ok(ApiResponse.success("OTP envoyé avec succès", response));
    }

    @PostMapping("/verify-otp")
    @Operation(summary = "Vérifier un OTP", description = "Valide le code OTP et le marque comme vérifié (valide=true)")
    public ResponseEntity<ApiResponse<OtpResponse>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        OtpResponse response = authHelper.handleVerifyOtp(request);
        return ResponseEntity.ok(ApiResponse.success("OTP vérifié avec succès", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion", description = "Authentification via téléphone + PIN. Le PIN est vérifié par banque1_api via OpenFeign")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authHelper.handleLogin(request);
        return ResponseEntity.ok(ApiResponse.success("Connexion réussie", response));
    }

    @GetMapping("/check/{telephone}")
    @Operation(
            summary = "[Interne] Vérifier l'état de l'OTP",
            description = "Appelé par banque1_api avant la création d'un compte. Retourne true si un OTP valide " +
                    "(valide=true, utilise=false) existe pour ce téléphone. Protégé par clé API interne."
    )
    public ResponseEntity<ApiResponse<Boolean>> checkOtp(@PathVariable String telephone) {
        boolean isValid = authHelper.handleCheckOtp(telephone);
        return ResponseEntity.ok(ApiResponse.success("Vérification OTP", isValid));
    }

    @PostMapping("/consume/{telephone}")
    @Operation(
            summary = "[Interne] Consommer l'OTP",
            description = "Appelé par banque1_api juste après la création réussie d'un compte, pour marquer " +
                    "l'OTP comme utilisé et empêcher sa réutilisation. Protégé par clé API interne."
    )
    public ResponseEntity<ApiResponse<Void>> consumeOtp(@PathVariable String telephone) {
        authHelper.handleConsumeOtp(telephone);
        return ResponseEntity.ok(ApiResponse.success("OTP consommé"));
    }

    @GetMapping("/validate-token")
    @Operation(
            summary = "Valider un token JWT",
            description = "Retourne true si le token Bearer fourni en header est valide et non expiré",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<ApiResponse<Boolean>> validateToken(
            @RequestHeader("Authorization") String authHeader) {
        boolean isValid = authHelper.handleValidateToken(authHeader);
        return ResponseEntity.ok(ApiResponse.success("Validation du token", isValid));
    }
}
