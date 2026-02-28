package kg.devcats.paysystem.paysystemaggregatorapi.config.mail;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    public void sendPasswordResetEmail(String to, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("Восстановление пароля");
        message.setText("""
                Вы запросили восстановление пароля.

                Перейдите по ссылке, чтобы установить новый пароль:
                %s

                Если это были не вы — просто проигнорируйте письмо.
                """.formatted(resetLink));

        mailSender.send(message);
    }
}
