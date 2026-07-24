package sn.auth.auth_api.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String telephone;
    private String nom;
    private String prenom;
    private String role;
    private LocalDateTime tokenExpiresAt;
}
