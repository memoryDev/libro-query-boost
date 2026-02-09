package memory.dev.libroqueryboost.book.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BookCategory {
    IT("IT"),
    ECONOMY("경제"),
    SCIENCE("과학"),
    TRAVEL("여행"),
    HISTORY("역사"),
    ART("예술"),
    HUMANITIES("인문"),
    SELF_DEVELOPMENT("자기계발");

    private final String description;
}
