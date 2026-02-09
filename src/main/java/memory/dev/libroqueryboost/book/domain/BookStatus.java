package memory.dev.libroqueryboost.book.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BookStatus {

    AVAILABLE("대출 가능"),
    RENTED("대출 중"),
    OUT_OF_STOCK("재고 없음"),
    LOST("분실");

    private final String description;
}
