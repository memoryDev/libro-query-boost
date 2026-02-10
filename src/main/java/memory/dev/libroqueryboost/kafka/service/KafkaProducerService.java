package memory.dev.libroqueryboost.kafka.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import memory.dev.libroqueryboost.kafka.dto.BookRentalEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaProducerService {
    
    // 카프카
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 쪽지 보내기 메서드
     * @param topic 어느 토픽에 붙을지
     */
    public void sendMessage(String topic, BookRentalEvent event) {
        
        // 1. 객체 -> JSON 문자열 반환
        String jsonMessage = objectMapper.writeValueAsString(event);

        log.info("[Kafka Producer] JSON 포장 완료: {}", jsonMessage);

        // 전송
        kafkaTemplate.send(topic, jsonMessage);

        log.info("[Kafka Producer] 카프카로 전송 완료");
    }
    
    
}
