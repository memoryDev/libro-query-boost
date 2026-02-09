package memory.dev.libroqueryboost.book.service;

public interface StockService {

    /**
     * 재고 감소 메서드
     */
    void decrease(Long bookId, int quantity);
}
