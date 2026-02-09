package memory.dev.libroqueryboost.book.service;

import memory.dev.libroqueryboost.book.domain.Book;
import memory.dev.libroqueryboost.book.domain.BookCategory;
import memory.dev.libroqueryboost.book.domain.BookStatus;
import memory.dev.libroqueryboost.book.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


@SpringBootTest
class StockConcurrencyTest {

    /**
     * 전략 패턴 적용
     * - "stockServiceV1" : 락 미적용(동시성 이슈 발생 예상)
     * - "stockServiceV2" : 비관적 락 (성공 예상)
     * - "stockServiceV2" : 낙관적 락
     */
    @Autowired
    @Qualifier("stockServiceV3")
    private StockService stockService;

    @Autowired
    private BookRepository bookRepository;

    private Long bookId;

    /**
     * 각 테스트 실행 전, 독립적인 테스트용 데이털르 생성하여 DB에 저장
     */
    @BeforeEach
    void setUp() {
        Book book = Book.of("책-동시성테스트", 5000, "저자-동시성테스트", BookCategory.IT, BookStatus.AVAILABLE, 100);
        bookRepository.save(book);

        this.bookId = book.getId();
    }

    @Test
    @DisplayName("동시성 이슈 발생 - 100명이 동시에 1권씩 주문하면 재고가 0이 되어야 한다.")
    void concurrency_test() throws InterruptedException{

        // Given: 100명의 사용자가 동시에 접속하는 상황 가정
        int threadCount = 100;

        // ExecutorService: 32개의 스레드로 구성된 스레드 풀 생성
        // Spring Boot의 톰캣 기본 스레드 풀 처럼 멀티 스레드 환경을 흉내 냄
        ExecutorService executorService = Executors.newFixedThreadPool(32);

        // CountDownLatch: 100개의 스레드 작업이 끝날떄까지 메인 스레드를 대기시키기 위한 동기화 장치
        // Latch가 100에서 0이 될때까지 문을 잠그고 기다림
        CountDownLatch latch = new CountDownLatch(threadCount);

        // when: 100번의 대출 요청 시도
        for (int i = 0; i < threadCount; i++) {
            executorService.execute(() -> {
                try {

                    // 실제 비즈니스 로직 실행(재고 1감소)
                    stockService.decrease(bookId, 1);
                } finally {
                    // 성공하든 실패하든 무조건 카운트를 1감소시켜야함.
                    latch.countDown();
                }
            });
        }

        // 모든 스레드의 작업이 끝날때 까지 메인 스레드는 여기서 멈춰 기다림
        latch.await();

        // Then: Db에서 최종 재고 확인
        Book actualBook = bookRepository.findById(bookId).orElseThrow();
        System.out.println("=========================================");
        System.out.println("기대 재고: 0개");
        System.out.println("실제 재고: " + actualBook.getStock() + "개"); // <-- 여기가 0이 아니면 동시성 이슈 발생!
        System.out.println("=========================================");

    }

}