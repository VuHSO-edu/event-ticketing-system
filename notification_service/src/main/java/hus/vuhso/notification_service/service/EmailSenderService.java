package hus.vuhso.notification_service.service;

import hus.vuhso.notification_service.entity.NotificationLog;
import hus.vuhso.notification_service.repository.EventRefRepository;
import hus.vuhso.notification_service.repository.NotificationLogRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailSenderService {

    private final JavaMailSender mailSender;
    private final NotificationLogRepository notificationLogRepository;
    private final EventRefRepository eventRefRepository;
    private final StringRedisTemplate redisTemplate;

    @Value("${app.mail.from:nv.vuhso@gmail.com}")
    private String mailFrom;

    @Value("${app.mail.base-url:http://localhost:5173}")
    private String baseUrl;

    @Value("${app.mail.gateway-url:http://localhost:8888}")
    private String gatewayUrl;

    private static final String NOTIFY_KEY_PREFIX = "notify:sent:";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public boolean sendNotification(String idempotencyKey, Long userId,
                                     String recipientEmail, Long eventId,
                                     String eventTitle) {
        String redisKey = NOTIFY_KEY_PREFIX + userId + ":" + eventId;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
            log.info("Skipping duplicate (Redis): user={}, event={}", userId, eventId);
            return false;
        }

        if (notificationLogRepository.existsByIdempotencyKey(idempotencyKey)) {
            log.info("Skipping duplicate (DB): idempotencyKey={}", idempotencyKey);
            return false;
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(recipientEmail);
            helper.setSubject("[EventTix] " + eventTitle + " - Don't Miss Out!");

            String html = buildHtmlEmail(eventId, eventTitle);
            helper.setText(html, true);

            mailSender.send(mimeMessage);

            log.info("Email sent: to={}, event={}, idempotencyKey={}",
                    recipientEmail, eventTitle, idempotencyKey);

            NotificationLog logEntry = NotificationLog.builder()
                    .idempotencyKey(idempotencyKey)
                    .userId(userId)
                    .eventId(eventId)
                    .eventTitle(eventTitle)
                    .recipientEmail(recipientEmail)
                    .sentAt(LocalDateTime.now())
                    .status("SENT")
                    .build();
            notificationLogRepository.save(logEntry);

            redisTemplate.opsForValue().set(redisKey, idempotencyKey, Duration.ofDays(7));

            return true;
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", recipientEmail, e.getMessage());

            NotificationLog failEntry = NotificationLog.builder()
                    .idempotencyKey(idempotencyKey)
                    .userId(userId)
                    .eventId(eventId)
                    .eventTitle(eventTitle)
                    .recipientEmail(recipientEmail)
                    .sentAt(LocalDateTime.now())
                    .status("FAILED")
                    .errorMessage(e.getMessage())
                    .build();
            notificationLogRepository.save(failEntry);

            throw new RuntimeException("Email sending failed", e);
        }
    }

    public boolean sendSimpleEmail(String to, String subject, String text) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, false);

            mailSender.send(mimeMessage);

            log.info("Simple email sent: to={}, subject={}", to, subject);

            NotificationLog logEntry = NotificationLog.builder()
                    .idempotencyKey("simple:" + UUID.randomUUID())
                    .userId(0L)
                    .eventId(0L)
                    .eventTitle(subject)
                    .recipientEmail(to)
                    .sentAt(LocalDateTime.now())
                    .status("SENT")
                    .build();
            notificationLogRepository.save(logEntry);

            return true;
        } catch (MessagingException e) {
            log.error("Failed to send simple email to {}: {}", to, e.getMessage());
            return false;
        }
    }

    private String buildHtmlEmail(Long eventId, String eventTitle) {
        var eventOpt = eventRefRepository.findById(eventId);
        String imageHtml = buildImageSection(eventOpt);
        String eventDescription = eventOpt.map(e -> e.getDescription() != null
                ? e.getDescription() : "").orElse("");
        String eventLocation = eventOpt.map(e -> e.getLocation() != null
                ? e.getLocation() : "Online").orElse("Online");
        String eventDate = eventOpt.map(e -> e.getEventDate() != null
                ? e.getEventDate().format(DATE_FMT) : "TBA").orElse("TBA");

        String eventUrl = baseUrl + "/events/" + eventId;

        return """
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>
                <body style="margin:0;padding:0;background-color:#f4f4f7;font-family:'Segoe UI',Arial,sans-serif;">
                <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background-color:#f4f4f7;">
                  <tr>
                    <td align="center" style="padding:30px 15px;">
                      <table role="presentation" width="600" cellpadding="0" cellspacing="0" style="background-color:#ffffff;border-radius:12px;overflow:hidden;box-shadow:0 4px 24px rgba(0,0,0,0.08);">

                        <!-- HEADER -->
                        <tr>
                          <td style="background:linear-gradient(135deg,#6c5ce7,#a29bfe);padding:30px 40px;text-align:center;">
                            <h1 style="color:#ffffff;font-size:24px;font-weight:700;margin:0 0 6px 0;">EventTix</h1>
                            <p style="color:rgba(255,255,255,0.85);font-size:14px;margin:0;">Discover Amazing Events</p>
                          </td>
                        </tr>

                        <!-- IMAGE -->
                        %s

                        <!-- CONTENT -->
                        <tr>
                          <td style="padding:30px 40px;">
                            <h2 style="color:#2d3436;font-size:22px;font-weight:700;margin:0 0 12px 0;">%s</h2>
                            <p style="color:#636e72;font-size:15px;line-height:1.7;margin:0 0 20px 0;">%s</p>

                            <!-- DETAILS BOX -->
                            <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background-color:#f8f9ff;border-radius:8px;margin-bottom:24px;">
                              <tr>
                                <td style="padding:16px 20px;">
                                  <table role="presentation" width="100%%" cellpadding="0" cellspacing="0">
                                    <tr>
                                      <td width="32" style="vertical-align:top;padding-top:2px;">
                                        <span style="font-size:18px;">&#128205;</span>
                                      </td>
                                      <td style="color:#2d3436;font-size:14px;line-height:1.6;">%s</td>
                                    </tr>
                                    <tr>
                                      <td width="32" style="vertical-align:top;padding-top:10px;">
                                        <span style="font-size:18px;">&#128197;</span>
                                      </td>
                                      <td style="color:#2d3436;font-size:14px;line-height:1.6;padding-top:10px;">%s</td>
                                    </tr>
                                  </table>
                                </td>
                              </tr>
                            </table>

                            <!-- CTA BUTTON -->
                            <table role="presentation" width="100%%" cellpadding="0" cellspacing="0">
                              <tr>
                                <td align="center">
                                  <a href="%s" target="_blank" style="display:inline-block;background:linear-gradient(135deg,#6c5ce7,#a29bfe);color:#ffffff;text-decoration:none;font-size:16px;font-weight:600;padding:14px 48px;border-radius:50px;">View Event & Book Tickets</a>
                                </td>
                              </tr>
                            </table>
                          </td>
                        </tr>

                        <!-- DIVIDER -->
                        <tr>
                          <td style="padding:0 40px;">
                            <hr style="border:none;border-top:1px solid #e9ecef;margin:0;">
                          </td>
                        </tr>

                        <!-- FOOTER -->
                        <tr>
                          <td style="padding:24px 40px 30px 40px;text-align:center;">
                            <p style="color:#b2bec3;font-size:12px;margin:0 0 6px 0;">You received this email because you use EventTix.</p>
                            <p style="color:#b2bec3;font-size:12px;margin:0;">&copy; 2026 <strong style="color:#6c5ce7;">EventTix</strong>. All rights reserved.</p>
                          </td>
                        </tr>

                      </table>
                    </td>
                  </tr>
                </table>
                </body>
                </html>
                """.formatted(imageHtml, eventTitle, eventDescription, eventLocation, eventDate, eventUrl);
    }

    private String buildImageSection(Optional<hus.vuhso.notification_service.entity.EventRef> eventOpt) {
        Long fileId = eventOpt.flatMap(e -> Optional.ofNullable(e.getFileId())).orElse(null);

        if (fileId != null) {
            String imageUrl = gatewayUrl + "/event/v1/files/" + fileId;
            return """
                            <tr>
                              <td style="padding:0;">
                                <img src="%s" alt="Event Banner" style="width:100%%;max-height:280px;display:block;object-fit:cover;">
                              </td>
                            </tr>
                    """.formatted(imageUrl);
        }

        return """
                            <tr>
                              <td style="background:linear-gradient(135deg,#dfe6e9,#b2bec3);height:140px;text-align:center;">
                                <span style="font-size:48px;">&#127903;</span>
                                <p style="color:#636e72;font-size:13px;margin:6px 0 0 0;font-style:italic;">Event details below</p>
                              </td>
                            </tr>
                """;
    }
}
