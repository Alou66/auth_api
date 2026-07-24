package sn.auth.auth_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import sn.auth.auth_api.model.OtpCode;

import java.util.Optional;

@Repository
public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {

    Optional<OtpCode> findTopByTelephoneAndCodeAndValideAndUtiliseOrderByCreatedAtDesc(
            String telephone, String code, boolean valide, boolean utilise);

    Optional<OtpCode> findTopByTelephoneAndValideAndUtiliseOrderByCreatedAtDesc(
            String telephone, boolean valide, boolean utilise);

    @Modifying
    void deleteByTelephoneAndValideAndUtilise(String telephone, boolean valide, boolean utilise);
}
