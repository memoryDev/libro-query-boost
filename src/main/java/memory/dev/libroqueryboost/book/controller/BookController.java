package memory.dev.libroqueryboost.book.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import memory.dev.libroqueryboost.book.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/books")
public class BookController {

    private final StockService stockServiceV4;

    @PostMapping("/{bookId}/decrease")
    public ResponseEntity<String> decreaseStokc(
            @PathVariable("bookId") Long bookId,
            @RequestParam(defaultValue = "1") int quantity
    ) {
        log.info("[API Request] 책 대출 요청 - BookId: {}, Quantity: {}", bookId, quantity);

        // 재고 감소
        stockServiceV4.decrease(bookId, quantity);
        
        return ResponseEntity.ok("대출 완료");
    }
}
