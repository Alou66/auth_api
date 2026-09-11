package sn.auth.auth_api.service.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import sn.auth.auth_api.exception.BadRequestException;

import java.util.List;
import java.util.Map;

/**
 * Envoie les emails OTP via l'API transactionnelle Brevo
 * (https://api.brevo.com/v3/smtp/email), authentifiée par clé API (header
 * "api-key", pas de compte SMTP à gérer côté serveur).
 */
@Service
@Slf4j
public class BrevoEmailSender implements EmailSender {

    private final RestClient restClient;
    private final String senderEmail;
    private final String senderName;

    public BrevoEmailSender(
            @Value("${brevo.api-key}") String apiKey,
            @Value("${brevo.sender.email}") String senderEmail,
            @Value("${brevo.sender.name}") String senderName) {
        this.senderEmail = senderEmail;
        this.senderName = senderName;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.brevo.com/v3")
                .defaultHeader("api-key", apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public void sendOtpEmail(String toEmail, String code, int expiryMinutes) {
        Map<String, Object> payload = Map.of(
                "sender", Map.of("name", senderName, "email", senderEmail),
                "to", List.of(Map.of("email", toEmail)),
                "subject", "Votre code de vérification",
                "htmlContent", buildHtml(code, expiryMinutes));

        try {
            restClient.post()
                    .uri("/smtp/email")
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
            log.info("OTP envoyé par email à {}", toEmail);
        } catch (RestClientException e) {
            log.error("Échec de l'envoi de l'email OTP à {}", toEmail, e);
            throw new BadRequestException("Impossible d'envoyer le code par email, veuillez réessayer");
        }
    }

    private String buildHtml(String code, int expiryMinutes) {
        return """
                <!DOCTYPE html>
                <html>
                  <body style="margin:0;padding:0;background-color:#f4f6f8;font-family:Arial,Helvetica,sans-serif;">
                    <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="padding:32px 0;">
                      <tr>
                        <td align="center">
                          <table role="presentation" width="480" cellpadding="0" cellspacing="0"
                                 style="background:#ffffff;border-radius:12px;overflow:hidden;box-shadow:0 2px 8px rgba(0,0,0,0.08);">
                            <tr>
                              <td style="background:#0b5fff;padding:24px;text-align:center;">
                                <h1 style="margin:0;color:#ffffff;font-size:20px;">Banque</h1>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:32px;text-align:center;">
                                <p style="margin:0 0 16px;color:#333333;font-size:15px;">
                                  Voici votre code de vérification :
                                </p>
                                <div style="display:inline-block;padding:16px 32px;background:#f0f4ff;border-radius:8px;">
                                  <span style="font-size:32px;letter-spacing:8px;font-weight:bold;color:#0b5fff;">%s</span>
                                </div>
                                <p style="margin:24px 0 0;color:#777777;font-size:13px;">
                                  Ce code expire dans %d minutes. Ne le partagez avec personne.
                                </p>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:16px 32px 24px;text-align:center;">
                                <p style="margin:0;color:#aaaaaa;font-size:12px;">
                                  Si vous n'êtes pas à l'origine de cette demande, ignorez cet email.
                                </p>
                              </td>
                            </tr>
                          </table>
                        </td>
                      </tr>
                    </table>
                  </body>
                </html>
                """.formatted(code, expiryMinutes);
    }
}
