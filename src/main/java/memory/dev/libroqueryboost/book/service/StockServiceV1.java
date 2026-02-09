package memory.dev.libroqueryboost.book.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import memory.dev.libroqueryboost.book.domain.Book;
import memory.dev.libroqueryboost.book.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("stockServiceV1")
@RequiredArgsConstructor
@Slf4j
public class StockServiceV1 implements StockService{

    private final BookRepository bookRepository;

    /**
     * 재고 감소(동시성 처리 X)
     * @param bookId 책 고유 ID
     * @param quantity 감소할 수량
     */
    @Override
    @Transactional
    public void decrease(Long bookId, int quantity) {
        // 1. 책 조회
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("책이 존재하지 않습니다."));

        // 2 .재고 감소
        book.descreaseStock(quantity);
    }
}
