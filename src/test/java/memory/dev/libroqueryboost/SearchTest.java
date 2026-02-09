package memory.dev.libroqueryboost;

import memory.dev.libroqueryboost.book.domain.Book;
import memory.dev.libroqueryboost.book.repository.BookRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class SearchTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("인덱스 없는 상태에서 검색 속도 측정")
    void searchNoIndex() {

        String keyword = "초보자를";

        long startTime = System.currentTimeMillis();

        List<Book> books = bookRepository.searchBooks(keyword, null, null, null);

        long endTime = System.currentTimeMillis();

        System.out.println("======================================");
        System.out.println("검색 결과 개수: " + books.size());
        System.out.println("걸린시간: " + (endTime - startTime) + "ms");
        System.out.println("======================================");

    }
}
