package memory.dev.libroqueryboost;

import memory.dev.libroqueryboost.book.domain.BookCategory;
import memory.dev.libroqueryboost.book.domain.BookStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@SpringBootTest
public class BulkInsertTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("500만 건 데이터 벌크 인서트 - JDBC Batch Update 활용")
    void bulkInsert() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        // 1. 데이터 생성용 상수
        final String[] PREFIXES = {"초보자를 위한", "완벽한", "실전", "하루만에 끝내는", "누구나 쉽게 배우는", "깊이 있는", "모던", "절대 강자", "소문난", "핵심만 찌르는"};
        final String[] SUBJECTS = {"자바", "스프링 부트", "JPA", "리액트", "파이썬", "인공지능", "주식 투자", "부동산", "유럽 여행", "심리학", "미적분", "세계사", "글쓰기", "마케팅", "협상"};
        final String[] SUFFIXES = {"입문", "가이드", "교과서", "정석", "마스터 클래스", "비법 노트", "핸드북", "완전 정복", "개론", "이야기"};
        final String[] AUTHORS = {"김철수", "이영희", "박민수", "최지훈", "정수진", "홍길동", "Martin", "Robert", "James", "Jessica"};

        // [중요] Enum 값들을 배열로 가져옵니다. (JPA 매핑을 위해 필수)
        final BookCategory[] CATEGORIES = BookCategory.values();

        Random random = new Random();

        // 2. 배치 설정
        final int TOTAL_COUNT = 5_000_000;
        final int BATCH_SIZE = 1000;

        List<Object[]> batchArgs = new ArrayList<>();

        // [수정] stock과 status 컬럼 추가!
        String sql = "INSERT INTO books (title, author, category, price, stock, status) VALUES (?, ?, ?, ?, ?, ?)";

        for (int i = 0; i < TOTAL_COUNT; i++) {
            // 랜덤 데이터 생성
            String title = PREFIXES[random.nextInt(PREFIXES.length)] + " " +
                    SUBJECTS[random.nextInt(SUBJECTS.length)] + " " +
                    SUFFIXES[random.nextInt(SUFFIXES.length)];

            String author = AUTHORS[random.nextInt(AUTHORS.length)];

            // [중요] Enum의 이름(String)을 DB에 저장해야 함 (예: "ECONOMY")
            // "경제" 같은 한글 설명이 들어가면 나중에 JPA에서 못 읽습니다.
            String category = CATEGORIES[random.nextInt(CATEGORIES.length)].name();

            int price = (random.nextInt(40) + 10) * 1000; // 10,000 ~ 50,000원

            // [추가] 재고는 1 ~ 100권 사이 랜덤
            int stock = random.nextInt(100) + 1;

            // [추가] 상태는 기본적으로 "AVAILABLE" (대출 가능)
            String status = BookStatus.AVAILABLE.name();

            // 순서 주의: title, author, category, price, stock, status
            batchArgs.add(new Object[]{title, author, category, price, stock, status});

            // 1000개가 차면 DB로 전송
            if (batchArgs.size() == BATCH_SIZE) {
                jdbcTemplate.batchUpdate(sql, batchArgs);
                batchArgs.clear();

                if ((i + 1) % 100_000 == 0) {
                    System.out.println((i + 1) + "건 저장 완료... (진행률: " + ((i + 1) * 100 / TOTAL_COUNT) + "%)");
                }
            }
        }

        // 남은 데이터 처리
        if (!batchArgs.isEmpty()) {
            jdbcTemplate.batchUpdate(sql, batchArgs);
        }

        stopWatch.stop();
        System.out.println("===========================================");
        System.out.println("데이터 생성 완료!");
        System.out.println("총 소요 시간: " + stopWatch.getTotalTimeSeconds() + "초");
        System.out.println("===========================================");
    }

}
