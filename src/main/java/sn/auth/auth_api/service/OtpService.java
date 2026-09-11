package sn.auth.auth_api.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.auth.auth_api.exception.BadRequestException;
import sn.auth.auth_api.model.OtpCode;
import sn.auth.auth_api.repository.OtpCodeRepository;
import sn.auth.auth_api.service.email.EmailSender;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OtpService {

    private final OtpCodeRepository otpCodeRepository;
    private final EmailSender emailSender;

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    public OtpCode sendOtp(String telephone, String email) {
        otpCodeRepository.deleteByTelephoneAndValideAndUtilise(telephone, false, false);

        OtpCode otpCode = OtpCode.builder()
                .telephone(telephone)
                .email(email)
                .code(generateCode())
                .valide(false)
                .utilise(false)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES))
                .build();

        OtpCode saved = otpCodeRepository.save(otpCode);

        emailSender.sendOtpEmail(email, saved.getCode(), OTP_EXPIRY_MINUTES);
        log.info("OTP généré pour {} (envoyé à {})", telephone, email);

        return saved;
    }

    public OtpCode verifyOtp(String telephone, String code) {
        OtpCode otpCode = otpCodeRepository
                .findTopByTelephoneAndCodeAndValideAndUtiliseOrderByCreatedAtDesc(telephone, code, false, false)
                .orElseThrow(() -> new BadRequestException("Code OTP invalide ou déjà vérifié"));

        if (LocalDateTime.now().isAfter(otpCode.getExpiresAt())) {
            throw new BadRequestException("Code OTP expiré");
        }

        otpCode.setValide(true);
        return otpCodeRepository.save(otpCode);
    }

    @Transactional(readOnly = true)
    public boolean isOtpValid(String telephone) {
        return otpCodeRepository
                .findTopByTelephoneAndValideAndUtiliseOrderByCreatedAtDesc(telephone, true, false)
                .map(otp -> LocalDateTime.now().isBefore(otp.getExpiresAt()))
                .orElse(false);
    }

    public void markOtpAsUsed(String telephone) {
        otpCodeRepository
                .findTopByTelephoneAndValideAndUtiliseOrderByCreatedAtDesc(telephone, true, false)
                .ifPresent(otp -> {
                    otp.setUtilise(true);
                    otpCodeRepository.save(otp);
                });
    }

    private String generateCode() {
        int code = 100000 + RANDOM.nextInt(900000);
        return String.valueOf(code);
    }
}
