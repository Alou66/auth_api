package sn.auth.auth_api.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "Le numéro de téléphone est obligatoire")
    @Pattern(regexp = "^[0-9]{9}$", message = "Le numéro de téléphone doit contenir 9 chiffres")
    private String telephone;

    @NotBlank(message = "Le PIN est obligatoire")
    @Pattern(regexp = "^[0-9]{4,6}$", message = "Le PIN doit contenir entre 4 et 6 chiffres")
    private String pin;
}
