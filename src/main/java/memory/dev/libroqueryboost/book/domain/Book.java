package memory.dev.libroqueryboost.book.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@Getter
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private Integer price;
    private String author;

    @Enumerated(EnumType.STRING)
    private BookCategory category;
    //private String category;
    @Enumerated(EnumType.STRING)
    private BookStatus status;
    //private String status;
    private Integer stock;

    @Version
    private Long version = 0L;

    public static Book of(String title, Integer price, String author, BookCategory category, BookStatus status, Integer stock) {
        Book book = new Book();
        book.title = title;
        book.price = price;
        book.author = author;
        book.category = category;
        book.status = status;
        book.stock = stock;
        return book;
    }

    // 재고 감소
    public void descreaseStock(int quantity) {

        if (this.stock - quantity < 0) {
            throw new IllegalArgumentException("재고가 부족합니다. (현재 재고: " + this.stock + ")");
        }

        this.stock -= quantity;
    }
}
