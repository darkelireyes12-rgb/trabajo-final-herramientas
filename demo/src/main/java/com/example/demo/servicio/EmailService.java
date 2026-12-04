package com.example.demo.servicio;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.demo.excepcion.ReglaNegocioException;

/**
 * Envía correos mediante la API HTTP de Brevo
 * (https://api.brevo.com/v3/smtp/email).
 * Se usa HTTP (puerto 443) en lugar de SMTP porque Railway (plan Trial) bloquea
 * 587/465.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private static final String BREVO_URL = "https://api.brevo.com/v3/smtp/email";
    private static final String ASUNTO = "FitWeb - Recuperación de Contraseña";

    private final String apiKey;
    private final String senderEmail;
    private final HttpClient httpClient;

    public EmailService(@Value("${brevo.api-key:}") String apiKey,
            @Value("${brevo.sender-email:darkelireyes12@gmail.com}") String senderEmail) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.senderEmail = senderEmail;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public void enviarToken(String destino, String token) {
        if (apiKey.isBlank()) {
            log.error("[EmailService] brevo.api-key está vacío: define la variable de entorno BREVO_API_KEY.");
            System.err.println("[EmailService] BREVO_API_KEY no configurada; no se puede enviar el correo.");
            throw new ReglaNegocioException(
                    "No se pudo enviar el correo: el servicio de correo (Brevo) no está configurado.");
        }

        String texto = "Hola,\n\nTu código de recuperación es: " + token
                + "\n\nSi no lo solicitaste, ignora este mensaje."
                + "\n\nAtentamente,\nEl equipo de FitWeb.";

        String json = "{\"sender\":{\"name\":\"FitWeb\",\"email\":" + jsonString(senderEmail) + "},"
                + "\"to\":[{\"email\":" + jsonString(destino) + "}],"
                + "\"subject\":" + jsonString(ASUNTO) + ","
                + "\"textContent\":" + jsonString(texto) + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BREVO_URL))
                .timeout(Duration.ofSeconds(20))
                .header("api-key", apiKey)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, java.nio.charset.StandardCharsets.UTF_8))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(java.nio.charset.StandardCharsets.UTF_8));
            int status = response.statusCode();
            if (status < 200 || status >= 300) {
                log.error("[EmailService] Brevo respondió HTTP {}: {}", status, response.body());
                System.err.println("[EmailService] Brevo respondió HTTP " + status + ": " + response.body());
                throw new ReglaNegocioException(
                        "No se pudo enviar el correo de recuperación (Brevo respondió con error " + status
                                + "). Revisa la API key y el remitente configurado.");
            }
            log.info("[EmailService] Correo de recuperación enviado vía Brevo (HTTP {}).", status);
        } catch (IOException e) {
            log.error("[EmailService] Error de red al llamar a Brevo", e);
            System.err.println("[EmailService] Error de red al llamar a Brevo: " + e);
            throw new ReglaNegocioException(
                    "No se pudo enviar el correo de recuperación: error de conexión con el servicio de correo.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[EmailService] Envío a Brevo interrumpido", e);
            System.err.println("[EmailService] Envío a Brevo interrumpido: " + e);
            throw new ReglaNegocioException(
                    "No se pudo enviar el correo de recuperación: la operación fue interrumpida.");
        }
    }

    /** Serializa un texto como literal de cadena JSON (con comillas y escapes). */
    private static String jsonString(String valor) {
        String s = valor == null ? "" : valor;
        StringBuilder sb = new StringBuilder(s.length() + 2).append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}
