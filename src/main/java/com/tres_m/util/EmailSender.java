package com.tres_m.util;

import com.tres_m.entity.User;
import jakarta.inject.Singleton;

import java.util.HashMap;
import java.util.Map;

@Singleton
public class EmailSender {

    private final EmailService emailService;

    public EmailSender(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Envia email de registro com usuário e senha.
     *
     * @param user User registrado
     * @param password senha gerada
     * @param serverUrl URL do frontend
     */
    public void sendEmailToUser(User user, String password, String serverUrl) {
        try {
            String htmlTemplate = emailService.loadHtmlTemplate("emailTemplate");

            Map<String, String> variables = new HashMap<>();
            variables.put("serverUrl", serverUrl);
            variables.put("name", user.getFirstName() + " " + user.getLastName());
            variables.put("user", user.getUsername());
            variables.put("password", password);

            String populatedHtml = emailService.populateTemplateVariables(htmlTemplate, variables);

            emailService.sendEmail(
                    user.getEmail(),
                    "Registo no aplicativo da OPEN_CONDOMINIO",
                    populatedHtml
            );
        } catch (Exception e) {
            e.printStackTrace(); // Log do erro, mas não quebra fluxo
        }
    }

    /**
     * Envia email de convite para registrar ou entrar em um complexo.
     *
     * @param emailDestination email do convidado
     * @param complexName nome do condomínio
     * @param roleType role do convidado
     * @param codeLink código/link do convite
     * @param frontendUrl URL base do frontend
     */
    public void sendInvitationEmail(
            String emailDestination,
            String complexName,
            String roleType,
            String codeLink,
            String frontendUrl
    ) {
        try {
            String htmlTemplate = emailService.loadHtmlTemplate("invitationTemplate");

            String invitationUrl = frontendUrl + "/#/invitation/" + codeLink;

            Map<String, String> variables = new HashMap<>();
            variables.put("complexName", complexName);
            variables.put("roleType", roleType);
            variables.put("invitationLink", invitationUrl);

            String populatedHtml = emailService.populateTemplateVariables(htmlTemplate, variables);

            emailService.sendEmail(
                    emailDestination,
                    "Convite para o condomínio " + complexName,
                    populatedHtml
            );
        } catch (Exception e) {
            e.printStackTrace(); // Log do erro
        }
    }

    public void sendOtp(User user) throws Exception {
        String htmlTemplate = emailService.loadHtmlTemplate("otpTemplate");

        Map<String, String> variables = new HashMap<>();
        variables.put("name", user.getFirstName() + " " + user.getLastName());
        variables.put("otp", user.getOtpCode());

        String populatedHtml = emailService.populateTemplateVariables(htmlTemplate, variables);

        emailService.sendEmail(
                user.getEmail(),
                "Código de Verificação (OTP)",
                populatedHtml
        );
    }

}
