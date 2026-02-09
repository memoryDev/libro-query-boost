package memory.dev.libroqueryboost.book.repository;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import memory.dev.libroqueryboost.book.domain.Book;
import memory.dev.libroqueryboost.book.domain.QBook;
import org.springframework.util.StringUtils;

import java.util.List;

@RequiredArgsConstructor
public class BookRepositoryCustomImpl implements BookRepositoryCustom{

    private final JPAQueryFactory queryFactory;

    @Override
    public List<Book> searchBooks(String titleCondition, String authorCondition, Integer minPrice, Integer maxPrice) {

       return queryFactory
                .selectFrom(QBook.book)
                .where(
                        titleLike(titleCondition),
                        authorLike(authorCondition),
                        priceBetween(minPrice, maxPrice)
                )
               //.orderBy(QBook.book.price.desc()) // [추가] 가격 비싼 순으로 정렬
                .limit(100)
                .fetch();
    }

    @Override
    public List<Book> searchBooksLegacy(int offset, int limit) {
        return queryFactory
                .selectFrom(QBook.book)
                .orderBy(QBook.book.id.asc())
                .offset(offset)
                .limit(limit)
                .fetch();
    }

    @Override
    public List<Book> searchBooksNoOffset(Long lastBookId, int limit) {
        return queryFactory
                .selectFrom(QBook.book)
                .where(gtBookId(lastBookId))
                .orderBy(QBook.book.id.asc())
                .limit(limit)
                .fetch();
    }

    // --- 동적 쿼리 조건 ---
    private BooleanExpression titleLike(String title) {
        //return StringUtils.hasText(title) ? QBook.book.title.contains(title) : null;
        return StringUtils.hasText(title) ? QBook.book.title.startsWith(title) : null;
    }

    private BooleanExpression authorLike(String author) {
        return StringUtils.hasText(author) ? QBook.book.author.contains(author) : null;
    }

    private BooleanExpression priceBetween(Integer min, Integer max) {

        if (min == null && max == null) return null; // 둘다 입력 없을시
        if (min != null && max != null) return QBook.book.price.between(min, max);

        // 최소 가격만 입력했을시
        if (min != null && max == null) return QBook.book.price.goe(min);
        // 최대 가격만 입력했을시
        return QBook.book.price.loe(max);

    }

    private BooleanExpression gtBookId(Long bookId) {
        return bookId == null ? null : QBook.book.id.gt(bookId);
    }




}
