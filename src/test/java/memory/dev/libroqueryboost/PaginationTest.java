package memory.dev.libroqueryboost;

import memory.dev.libroqueryboost.book.repository.BookRepositoryCustom;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class PaginationTest {

    @Autowired
    private BookRepositoryCustom bookRepository;

    @Test
    @DisplayName("400만 번째 페이지 조회: Offset vs No-Offset 속도 비교")
    void comparePaging() {
        int offset = 4_000_000;
        int limit = 10;
        Long lastId = 4_000_000L;

        // legacy 사용
        long startTime = System.currentTimeMillis();
        bookRepository.searchBooksLegacy(offset, limit);
        long legacyTime = System.currentTimeMillis() - startTime;

        startTime = System.currentTimeMillis();
        bookRepository.searchBooksNoOffset(lastId, limit);
        long noOffsetTime = System.currentTimeMillis() - startTime;

        // 결과
        System.out.println("===========================================\n");
        System.out.println("legacyTime (Offset):" + legacyTime + " ms");
        System.out.println("noOffsetTime (Cursor):" + noOffsetTime + " ms");

        if (noOffsetTime > 0) {
            System.out.println("성능 차이: 약 " + (legacyTime / noOffsetTime) + "배 빠름");
        } else {
            System.out.println("성능 차이: 측정 불가 (너무 빨라서 0ms 나옴)");
        }
        System.out.println("===========================================\n");



    }
}
