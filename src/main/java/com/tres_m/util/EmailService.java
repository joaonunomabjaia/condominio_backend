package com.tres_m.util;

import io.micronaut.context.env.Environment;
import io.micronaut.core.io.ResourceLoader;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import javax.mail.*;
import javax.mail.internet.InternetAddress;

import javax.mail.internet.MimeMessage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

@Singleton
public class EmailService {

    private final Environment environment;
    private final ResourceLoader resourceLoader;

    @Inject
    public EmailService(Environment environment, ResourceLoader resourceLoader) {
        this.environment = environment;
        this.resourceLoader = resourceLoader;
    }

    public void sendEmail(String to, String subject, String htmlContent) throws MessagingException {

        String username = environment.getProperty("micronaut.email.mailer.smtp.username", String.class).orElse("");
        String password = environment.getProperty("micronaut.email.mailer.smtp.password", String.class).orElse("");
        String host = environment.getProperty("micronaut.email.mailer.smtp.host", String.class).orElse("");
        int port = environment.getProperty("micronaut.email.mailer.smtp.port", Integer.class).orElse(2525);
        boolean tls = environment.getProperty("micronaut.email.mailer.smtp.tls", Boolean.class).orElse(false);
        String from = environment.getProperty("micronaut.email.mailer.smtp.from", String.class).orElse("");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", String.valueOf(tls));
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));

        // Create session
        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        // Create message
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);
        message.setContent(htmlContent, "text/html");

        // Send message
        Transport.send(message);

    }

    public String loadHtmlTemplate(String templateName) throws IOException {
        String path = "/templates/" + templateName + ".html";
        try (InputStream is = getClass().getResourceAsStream(path)) {

            if (is == null) {
                throw new IOException("Template not found: " + path);
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8))) {

                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    public String populateTemplateVariables(String html, Map<String, String> variables) {
        String out = html;

        for (Map.Entry<String, String> e : variables.entrySet()) {
            out = out.replace("${" + e.getKey() + "}", e.getValue());
        }

        return out;
    }
}
