package hus.vuhso.notification_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Properties;

@RestController
@RequestMapping("/api/test")
public class TestEmailController {

    @PostMapping("/send-email")
    public ResponseEntity<String> sendTestEmail(
            @RequestParam(defaultValue = "nv.vuhso@gmail.com") String to) {

        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost("smtp.gmail.com");
        mailSender.setPort(587);
        mailSender.setUsername("nv.vuhso@gmail.com");
        mailSender.setPassword(System.getenv().getOrDefault("GMAIL_APP_PASSWORD", ""));

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.debug", "true");

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("nv.vuhso@gmail.com");
            message.setTo(to);
            message.setSubject("[EventTix] Test Email - Notification Service");
            message.setText("""
                    Xin chào!

                    Đây là email test từ Event Ticketing System.

                    Nếu bạn nhận được email này, chức năng gửi mail của notification_service
                    đã hoạt động chính xác qua Gmail SMTP.

                    Cấu hình:
                    - SMTP Host: smtp.gmail.com
                    - Port: 587
                    - Auth: STARTTLS

                    — EventTix Team
                    """);

            mailSender.send(message);
            return ResponseEntity.ok("Email sent successfully to " + to);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to send email: " + e.getMessage());
        }
    }
}
