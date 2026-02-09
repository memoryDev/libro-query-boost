package memory.dev.libroqueryboost;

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

        // 1. 데이터 생성용 상수 배열 (Factory 로직 내장)
        final String[] PREFIXES = {"초보자를 위한", "완벽한", "실전", "하루만에 끝내는", "누구나 쉽게 배우는", "깊이 있는", "모던", "절대 강자", "소문난", "핵심만 찌르는"};
        final String[] SUBJECTS = {"자바", "스프링 부트", "JPA", "리액트", "파이썬", "인공지능", "주식 투자", "부동산", "유럽 여행", "심리학", "미적분", "세계사", "글쓰기", "마케팅", "협상"};
        final String[] SUFFIXES = {"입문", "가이드", "교과서", "정석", "마스터 클래스", "비법 노트", "핸드북", "완전 정복", "개론", "이야기"};
        final String[] AUTHORS = {"김철수", "이영희", "박민수", "최지훈", "정수진", "홍길동", "Martin", "Robert", "James", "Jessica"};
        final String[] CATEGORIES = {"IT", "경제", "여행", "인문", "자기계발", "역사", "과학", "예술"};

        Random random = new Random();

        // 2. 배치 설정
        final int TOTAL_COUNT = 5_000_000; // 500만 건
        final int BATCH_SIZE = 1000;       // 1000개씩 끊어서 DB에 전송

        List<Object[]> batchArgs = new ArrayList<>();
        String sql = "INSERT INTO books (title, author, category, price) VALUES (?, ?, ?, ?)";

        for (int i = 0; i < TOTAL_COUNT; i++) {
            // 랜덤 데이터 생성
            String title = PREFIXES[random.nextInt(PREFIXES.length)] + " " +
                    SUBJECTS[random.nextInt(SUBJECTS.length)] + " " +
                    SUFFIXES[random.nextInt(SUFFIXES.length)];
            String author = AUTHORS[random.nextInt(AUTHORS.length)];
            String category = CATEGORIES[random.nextInt(CATEGORIES.length)];
            int price = (random.nextInt(40) + 10) * 1000; // 10,000 ~ 50,000원

            batchArgs.add(new Object[]{title, author, category, price});

            // 1000개가 차면 DB로 전송하고 리스트 비우기
            if (batchArgs.size() == BATCH_SIZE) {
                jdbcTemplate.batchUpdate(sql, batchArgs);
                batchArgs.clear();

                // 진행 상황 로그 (너무 자주 찍으면 느려지니 10만 건마다 출력)
                if ((i + 1) % 100_000 == 0) {
                    System.out.println((i + 1) + "건 저장 완료...");
                }
            }
        }

        // 남은 데이터 처리
        if (!batchArgs.isEmpty()) {
            jdbcTemplate.batchUpdate(sql, batchArgs);
        }

        stopWatch.stop();
        System.out.println("===========================================");
        System.out.println("총 소요 시간: " + stopWatch.getTotalTimeSeconds() + "초");
        System.out.println("===========================================");


    }

}
