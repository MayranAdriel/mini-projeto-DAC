package br.edu.ifpb.dac.chargemanager.infra.mail;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import br.edu.ifpb.dac.chargemanager.business.domain.Customer;
import br.edu.ifpb.dac.chargemanager.business.exception.ExternalServiceException;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeEmailNotifierPort;
import br.edu.ifpb.dac.chargemanager.infra.config.MailNotificationProperties;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class JavaMailChargeEmailNotifier implements ChargeEmailNotifierPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(JavaMailChargeEmailNotifier.class);

    private final JavaMailSender mailSender;
    private final MailNotificationProperties properties;

    public JavaMailChargeEmailNotifier(
            JavaMailSender mailSender,
            MailNotificationProperties properties
    ) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @Override
    public void sendStatusChangeNotification(Customer customer, Charge charge, ChargeStatus previousStatus) {
        if (!properties.enabled()) {
            LOGGER.info(
                    "Mail delivery disabled; skipping status notification ({} -> {}) for charge {} to {}",
                    previousStatus,
                    charge.status(),
                    charge.id(),
                    customer.email()
            );
            return;
        }

        String subject = buildSubject(charge);
        String body = buildBody(customer, charge, previousStatus);
        String fromAddress = (properties.senderAddress() == null || properties.senderAddress().isBlank())
                ? "noreply@cobrancas-pix.local"
                : properties.senderAddress().trim();

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, false, StandardCharsets.UTF_8.name());
            helper.setFrom(fromAddress);
            helper.setTo(customer.email());
            helper.setSubject(subject);
            helper.setText(body, false);
            mailSender.send(mimeMessage);
            LOGGER.info(
                    "Sent status notification e-mail ({} -> {}) for charge {} to {}",
                    previousStatus,
                    charge.status(),
                    charge.id(),
                    customer.email()
            );
        } catch (Exception exception) {
            if (properties.failOnDeliveryError()) {
                throw new ExternalServiceException("Failed to deliver notification e-mail", exception);
            }
            LOGGER.warn(
                    "Unable to deliver e-mail to {} for charge {} (status {}): {}",
                    customer.email(),
                    charge.id(),
                    charge.status(),
                    exception.getMessage()
            );
        }
    }

    private String buildSubject(Charge charge) {
        return "Atualizacao de Cobranca PIX [" + charge.status().name() + "] - " + charge.description();
    }

    private String buildBody(Customer customer, Charge charge, ChargeStatus previousStatus) {
        StringBuilder builder = new StringBuilder();
        builder.append("Ola, ").append(customer.name()).append("!\n\n");
        builder.append("O status da sua cobranca PIX foi atualizado.\n\n");
        builder.append("Identificador: ").append(charge.id()).append("\n");
        builder.append("Descricao: ").append(charge.description()).append("\n");
        builder.append("Valor: R$ ").append(charge.amount()).append("\n");
        builder.append("Vencimento: ").append(charge.dueDate()).append("\n");
        if (previousStatus != null) {
            builder.append("Status anterior: ").append(previousStatus.name()).append("\n");
        }
        builder.append("Novo status: ").append(charge.status().name()).append("\n");

        if (charge.status() == ChargeStatus.REGISTERED) {
            if (charge.pixCopyPaste() != null && !charge.pixCopyPaste().isBlank()) {
                builder.append("\nPIX Copia e Cola:\n").append(charge.pixCopyPaste()).append("\n");
            }
            if (charge.invoiceUrl() != null && !charge.invoiceUrl().isBlank()) {
                builder.append("\nLink de pagamento: ").append(charge.invoiceUrl()).append("\n");
            }
        }

        builder.append("\nAtenciosamente,\nEquipe Charge Manager");
        return builder.toString();
    }
}
