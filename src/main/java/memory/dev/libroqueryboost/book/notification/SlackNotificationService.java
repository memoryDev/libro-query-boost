package memory.dev.libroqueryboost.book.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class SlackNotificationService {

    @Value("${slack.webhook.url}")
    private String slackWebHookUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendMessage(String message) {

        Map<String, String> request = new HashMap<>();
        request.put("text", message);

        restTemplate.postForEntity(slackWebHookUrl, request, String.class);

        log.info("슬랙 알림 전송 성공: {}", message);
    }

}
