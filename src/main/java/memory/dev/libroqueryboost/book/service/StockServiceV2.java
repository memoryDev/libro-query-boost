package memory.dev.libroqueryboost.book.service;

import lombok.RequiredArgsConstructor;
import memory.dev.libroqueryboost.book.domain.Book;
import memory.dev.libroqueryboost.book.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("stockServiceV2")
@RequiredArgsConstructor
public class StockServiceV2 implements StockService{

    private final BookRepository bookRepository;

    @Override
    @Transactional
    public void decrease(Long bookId, int quantity) {
        // 비관적 락을 건 조회 (줄 세우기)
        Book book = bookRepository.findByIdWithPessimisticLock(bookId).orElseThrow();

        // 2. 재고 감소
        book.descreaseStock(quantity);
    }
}
