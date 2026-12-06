package ci.salveregina.app;

import ci.salveregina.app.infrastructure.adapter.out.payment.GeniusPaySignatureValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class GeniusPaySignatureValidatorTest {

    private final GeniusPaySignatureValidator validator = new GeniusPaySignatureValidator();

    private String hmacSha256(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @Test
    @DisplayName("Doit valider la signature officielle GeniusPay avec X-Webhook-Timestamp")
    void doitValiderSignatureOfficielleAvecTimestamp() throws Exception {
        String secret = "whsec_test_secret";
        String timestamp = "1735587600";
        String payload = "{\"event\":\"payment.success\",\"data\":{\"reference\":\"TXN-001\"}}";
        String signature = hmacSha256(timestamp + "." + payload, secret);

        assertThat(validator.verifierSignature(signature, timestamp, payload, secret)).isTrue();
    }

    @Test
    @DisplayName("Doit rejeter une signature invalide lorsque le secret est configuré")
    void doitRejeterSignatureInvalide() {
        String secret = "whsec_test_secret";
        String timestamp = "1735587600";
        String payload = "{\"event\":\"payment.success\"}";

        assertThat(validator.verifierSignature("signature_fausse", timestamp, payload, secret)).isFalse();
        assertThat(validator.verifierSignature(null, timestamp, payload, secret)).isFalse();
    }
}
