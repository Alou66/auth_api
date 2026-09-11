package sn.auth.auth_api.service.email;

public interface EmailSender {

    void sendOtpEmail(String toEmail, String code, int expiryMinutes);
}
