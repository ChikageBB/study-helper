package ru.itis.studyhelper.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;
import ru.itis.studyhelper.properties.ResendProperties;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationService {

    private static final MediaType JSON = MediaType.parse("application/json");
    
    private final ResendProperties props;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build();

    public void sendWelcomeEmail(String toEmail, String fullName) {
        String subject = "Добро пожаловать на StudyHelper!";
        String text = String.format("""
                Здравствуйте, %s!
                
                Вы успешно зарегистрировались на платформе StudyHelper.
                Теперь вы можете задавать вопросы, отвечать другим студентам
                и делиться учебными материалами.
                
                С уважением, команда StudyHelper.
                """, fullName);
        send(toEmail, subject, text);
    }

    public void sendResponseNotification(String toEmail, String authorName, String requestTitle) {
        String subject = "Новый ответ на ваш вопрос";
        String text = String.format("""
                Здравствуйте, %s!

                На ваш вопрос «%s» появился новый ответ.
                Войдите на платформу, чтобы его просмотреть.

                С уважением, команда StudyHelper.
                """, authorName, requestTitle);
        send(toEmail, subject, text);
    }

    private void send(String toEmail, String subject, String text) {
        if (props.api().key().isBlank()) {
            log.warn("Resend не настроен — письмо не отправлено для {}", toEmail);
            return;
        }

        String json = """
                {
                  "from": "%s",
                  "to": ["%s"],
                  "subject": "%s",
                  "text": "%s"
                }
                """.formatted(
                escape(props.from()),
                escape(toEmail),
                escape(subject),
                escape(text)
        );

        Request request = new Request.Builder()
                .url("https://api.resend.com/emails")
                .addHeader("Authorization", "Bearer " + props.api().key())
                .post(RequestBody.create(json, JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                log.info("Email отправлен: {} → {}", subject, toEmail);
            } else {
                log.error("Ошибка Resend: {} — {}", response.code(),
                        response.body() != null ? response.body().string() : "");
            }
        } catch (IOException e) {
            log.error("Ошибка при отправке email на {}: {}", toEmail, e.getMessage());
        }
    }

    private static String escape(String s) {
        return s == null ? "" : s
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
}
