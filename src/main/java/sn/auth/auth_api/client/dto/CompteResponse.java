package sn.auth.auth_api.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompteResponse {

    private Long id;
    private String telephone;
    private String nom;
    private String prenom;
    private String role;
    private boolean actif;
}
