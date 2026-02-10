package memory.dev.libroqueryboost.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookRentalEvent {
    private Long bookId;
    private int quantity;
    private Long userId;
    private String message;
}
