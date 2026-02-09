# ⚡ Libro Query Boost (대용량 트래픽 성능 최적화 프로젝트)

## 1. 프로젝트 개요 (Overview)
**"500만 건 데이터 환경에서 조회 속도 94% 개선 및 동시성 제어 시스템 구축"**

본 프로젝트는 대용량 데이터 환경에서 발생할 수 있는 **성능 병목(Slow Query)**과 **데이터 정합성(Concurrency)** 문제를 해결하기 위해 시작되었습니다.
단순한 기능 구현을 넘어, **인덱스 튜닝, 커서 기반 페이징(No-Offset), 비관적/낙관적 락**을 단계별로 적용하며 기술적 근거를 바탕으로 성능을 최적화했습니다.

* **개발 기간**: 2024.0X.0X ~ 2024.0X.0X
* **개발 인원**: 1인 (Backend Engineering)

## 2. 브랜치 전략 (Branch Strategy)
이 프로젝트는 기술적 과제 해결 과정에 따라 브랜치를 분리하여 관리하고 있습니다.

| 브랜치 (Branch) | 설명 (Description) | 주요 기술 |
| :--- | :--- | :--- |
| **`main`** | **[Step 1] 조회 성능 최적화** | Index Tuning, No-Offset Paging, Querydsl |
| **`feat/concurrency`** | **[Step 2] 동시성 제어 및 락** | Pessimistic Lock, Optimistic Lock + Retry, Strategy Pattern |

> *💡 **Tip**: 동시성 제어(Lock) 관련 코드는 `feat/concurrency` 브랜치에서 확인하실 수 있습니다.*

## 3. 기술 스택 (Tech Stack)
* **Java**: 17
* **Framework**: Spring Boot 3.x, Spring Data JPA
* **Database**: MariaDB 10.11 (Docker), JDBC Template
* **Query**: Querydsl 5.0
* **Test**: JUnit 5, Mockito

---

## 4. 핵심 성과 1: 조회 성능 최적화 (Read Performance)
500만 건의 도서 데이터(`books`)를 대상으로 쿼리 튜닝을 진행했습니다.

### 4.1. 성능 개선 결과표
| 테스트 시나리오 | 개선 전 (Before) | 개선 후 (After) | 개선율 | 비고 |
| :--- | :--- | :--- | :--- | :--- |
| **대용량 Insert** | JPA saveAll() (Timeout) | JDBC Batch Update (**180s**) | **약 100배** | Bulk Insert 최적화 |
| **검색 (정렬 포함)** | Full Table Scan (**10.2s**) | Index Scan (**0.6s**) | **94% 단축** | 커버링 인덱스 고려 |
| **페이징 (400만 이후)** | Offset Paging (**3.5s**) | No-Offset (**0.01s**) | **350배 단축** | 커서 기반 페이징 적용 |

### 4.2. 주요 문제 해결 (Troubleshooting)
* **문제**: `OFFSET` 기반 페이징은 뒤로 갈수록 이전 데이터를 읽고 버리는 비용이 증가하여 속도가 급격히 저하됨.
* **해결**: `WHERE id < last_id LIMIT size` 형태의 **No-Offset(Cursor)** 방식을 도입, 데이터 위치와 무관하게 **O(1)**에 가까운 속도 보장.

---

## 5. 핵심 성과 2: 동시성 제어 (Concurrency Control)
인기 도서 대출 시나리오(선착순 100명 요청)를 가정하여 데이터 정합성 문제를 해결했습니다.
*(상세 코드는 `feat/concurrency` 브랜치 참조)*

### 5.1. 문제 상황 (Race Condition)
* **상황**: 재고가 100권인 도서에 100명의 사용자가 동시에 대출 요청.
* **결과(V1)**: 갱신 손실(Lost Update) 발생으로 실제 재고가 0이 아닌 **86**으로 남음.

### 5.2. 해결 전략 비교 (Strategy Analysis)
전략 패턴(Strategy Pattern)을 도입하여 상황에 맞는 락을 적용했습니다.

| 전략 (Strategy) | 방식 | 결과 (재고) | 장점 | 단점 |
| :--- | :--- | :--- | :--- | :--- |
| **V1. 락 미적용** | 일반 조회 | 실패 (86) | 빠름 | 정합성 깨짐 |
| **V2. 비관적 락** | `SELECT FOR UPDATE` | **성공 (0)** | **데이터 무결성 보장** | 동시성 처리량 저하 (대기 발생) |
| **V3. 낙관적 락** | `@Version` + Retry | **성공 (0)** | 락 비용 없음 | 충돌 시 재시도 오버헤드 발생 |

### 5.3. 기술적 의사결정
> **Why Pessimistic Lock?**
>
> 도서 대출은 **데이터의 정합성**이 최우선 가치입니다. 충돌이 빈번하게 발생하는 선착순 이벤트 상황에서는 낙관적 락의 재시도(Retry) 비용보다, 비관적 락의 대기 비용이 시스템 전체 관점에서 더 안정적이라 판단하여 **V2(비관적 락)**을 최종 채택했습니다.

---

## 6. 실행 방법 (How to run)

**1. 데이터베이스 실행 (Docker)**
```bash
docker-compose up -d