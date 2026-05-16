package hus.vuhso.notification_service.controller;

import hus.vuhso.notification_service.service.EmailSenderService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
@Slf4j
public class EmailController {

    private final EmailSenderService emailSenderService;

    @PostMapping("/send-email")
    public ResponseEntity<String> sendEmail(@RequestBody SendEmailRequest request) {
        boolean sent = emailSenderService.sendSimpleEmail(
                request.getTo(),
                request.getSubject(),
                request.getText()
        );

        if (sent) {
            return ResponseEntity.ok("Email sent successfully");
        } else {
            return ResponseEntity.internalServerError().body("Failed to send email");
        }
    }

    @Data
    public static class SendEmailRequest {
        private String to;
        private String subject;
        private String text;
    }
}
