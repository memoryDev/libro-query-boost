package memory.dev.libroqueryboost.kafka.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import memory.dev.libroqueryboost.book.notification.SlackNotificationService;
import memory.dev.libroqueryboost.kafka.dto.BookRentalEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final ObjectMapper objectMapper;
    private final SlackNotificationService slackNotificationService;

    @KafkaListener(topics = "book-rental-topic", groupId = "notification-group")
    public void listen(String jsonMessage) {

        log.info("[Consumer] 내용 도착했습니다. : {}", jsonMessage);

        // 역직렬화 (json -> 객체)
        BookRentalEvent event = objectMapper.readValue(jsonMessage, BookRentalEvent.class);

        // dto 내용 확인
        log.info("[Consume] 내용물 확인 완료");
        log.info("책 ID : {}", event.getBookId());
        log.info("책 수량 : {}", event.getQuantity());
        log.info("메세지 : {}", event.getMessage());

        // 알림 발송(슬랙)
        slackNotificationService.sendMessage(event.getMessage());
    }

}
