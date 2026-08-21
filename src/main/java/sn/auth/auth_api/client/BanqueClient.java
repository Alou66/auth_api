package sn.auth.auth_api.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import sn.auth.auth_api.client.dto.AuthenticateRequest;
import sn.auth.auth_api.client.dto.CompteResponse;
import sn.auth.auth_api.dto.ApiResponse;

@FeignClient(
        name = "banque-api",
        url = "${banque.api.url}",
        configuration = FeignInternalKeyConfig.class
)
public interface BanqueClient {

    @PostMapping("/api/comptes/authenticate")
    ApiResponse<CompteResponse> authenticate(@RequestBody AuthenticateRequest request);
}
