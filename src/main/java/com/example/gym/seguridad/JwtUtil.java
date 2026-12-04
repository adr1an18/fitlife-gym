package com.example.gym.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private static final String CLAVE_SECRETA = "FitLifeGymClaveSecretaSuperSegura2026JWT!";
    private static final long EXPIRACION_SEGUNDOS = 14400; // 4 horas

    public String generarToken(String username) {
        long ahora = Instant.now().getEpochSecond();
        long exp = ahora + EXPIRACION_SEGUNDOS;

        String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payloadJson = "{\"sub\":\"" + escapar(username) + "\",\"iat\":" + ahora + ",\"exp\":" + exp + "}";

        String header = base64Url(headerJson.getBytes(StandardCharsets.UTF_8));
        String payload = base64Url(payloadJson.getBytes(StandardCharsets.UTF_8));
        String contenido = header + "." + payload;
        String firma = firmarHmac(contenido);

        return contenido + "." + firma;
    }

    public String validarYObtenerUsuario(String token) {
        try {
            String[] partes = token.split("\\.");
            if (partes.length != 3) return null;

            String contenido = partes[0] + "." + partes[1];
            String firmaEsperada = firmarHmac(contenido);

            if (!MessageDigest.isEqual(
                    firmaEsperada.getBytes(StandardCharsets.UTF_8),
                    partes[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }

            String payloadJson = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8);

            Matcher expMatcher = Pattern.compile("\"exp\"\\s*:\\s*(\\d+)").matcher(payloadJson);
            if (!expMatcher.find() || Long.parseLong(expMatcher.group(1)) < Instant.now().getEpochSecond()) {
                return null;
            }

            Matcher subMatcher = Pattern.compile("\"sub\"\\s*:\\s*\"([^\"]+)\"").matcher(payloadJson);
            return subMatcher.find() ? subMatcher.group(1) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String firmarHmac(String datos) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(CLAVE_SECRETA.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return base64Url(mac.doFinal(datos.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Error firmando JWT", e);
        }
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}