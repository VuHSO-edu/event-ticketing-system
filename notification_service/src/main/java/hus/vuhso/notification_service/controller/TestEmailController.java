package hus.vuhso.notification_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestEmailController {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:nv.vuhso@gmail.com}")
    private String mailFrom;

    @PostMapping("/send-email")
    public ResponseEntity<String> sendTestEmail(
            @RequestParam(defaultValue = "nv.vuhso@gmail.com") String to) {

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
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
