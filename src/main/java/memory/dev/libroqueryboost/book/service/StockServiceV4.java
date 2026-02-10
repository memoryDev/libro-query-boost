package memory.dev.libroqueryboost.book.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import memory.dev.libroqueryboost.book.domain.Book;
import memory.dev.libroqueryboost.book.repository.BookRepository;
import memory.dev.libroqueryboost.kafka.dto.BookRentalEvent;
import memory.dev.libroqueryboost.kafka.service.KafkaProducerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("stockServiceV4")
@RequiredArgsConstructor
@Slf4j
public class StockServiceV4 implements StockService{

    private final BookRepository bookRepository;
    private final KafkaProducerService kafkaProducerService;


    /**
     * 재고 감소 로직
     * 1. DB에서 책 조회
     * 2. 수량 감소
     * 3. 카프카 알림 발송
     */
    @Override
    @Transactional
    public void decrease(Long bookId, int quantity) {
        try {
            // 비관적 락을 건 조회 (줄 세우기)
            Book book = bookRepository.findById(bookId).orElseThrow();

            // 2. 재고 감소
            book.descreaseStock(quantity);

            sendRentalEvent(bookId, quantity, "SUCCESS", "정상 대출 완료");

            log.info("재고 감소 완료 및 알림 이벤트 발행");
        } catch (IllegalArgumentException e) {
            sendRentalEvent(bookId, quantity, "FAILED", e.getMessage());
            log.warn("🚨 [Failed] 대출 실패 알림 발행: {}", e.getMessage());

            throw e;
        }
    }

    private void sendRentalEvent(Long bookId, int quantity, String status, String note) {
        String icon = status.equals("SUCCESS") ? "✅" : "🚨";

        String slackMessage = String.format(
                "📢 *[도서 대출 알림 - %s]* \n" +
                        "━━━━━━━━━━━━━━━━━━━━\n" +
                        "🔹 *대출 정보* \n" +
                        "• *도서 번호:* `%d` \n" +
                        "• *대출 권수:* `%d`권 \n" +
                        "• *처리 상태:* `%s` \n" +
                        "━━━━━━━━━━━━━━━━━━━━\n" +
                        "💡 _비고: %s_",
                status, bookId, quantity, status, note
        );

        // BookRentalEvent DTO 생성 (userId 등은 임시로 1L 설정)
        BookRentalEvent event = new BookRentalEvent(bookId, quantity, 1L, slackMessage);

        // 카프카 전송
        kafkaProducerService.sendMessage("book-rental-topic", event);
    }
}
