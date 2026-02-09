package memory.dev.libroqueryboost.book.repository;

import memory.dev.libroqueryboost.book.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long>, BookRepositoryCustom {
}
