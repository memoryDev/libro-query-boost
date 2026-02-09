package memory.dev.libroqueryboost.book.repository;

import memory.dev.libroqueryboost.book.domain.Book;

import java.util.List;

public interface BookRepositoryCustom {

    List<Book> searchBooks(String titleCondition, String authorCondition, Integer minPrice, Integer maxPrice);

    List<Book> searchBooksLegacy(int offset, int limit);
    List<Book> searchBooksNoOffset(Long lastBookId, int limit);
}
