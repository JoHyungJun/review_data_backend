# Backend 구현 계획 (초안)

이 문서는 현재 코드와 승인된 프로젝트 목표를 기준으로 개발 순서를 제안한다. 확정된 사실, 프로젝트 목표, 제안 및 개발자 결정이 필요한 항목을 구분하며, 이 계획만으로 미결 설계를 승인된 것으로 간주하지 않는다.

정확한 달력 일정은 첫 기능의 범위와 개발 가능 시간을 정한 뒤 산정한다. 아래 순서는 선행 조건과 산출물에 따른 마일스톤이다.

## 현재 기준

### 확인된 상태

- 저장소 기본 브랜치는 `main`, 기능 통합 브랜치는 `develop`이다. 작업 브랜치는 최신 `develop`에서 만들고, 작업 단위가 병합된 뒤 로컬 `develop`을 fast-forward pull한 다음 다음 브랜치를 시작한다.
- Java 21, Spring Boot 및 Gradle Wrapper 기반의 최소 프로젝트 골격이 있다.
- 회원가입 API 초안은 `POST /api/v1/users`로 email/password를 받고 성공 시 사용자 ID, email, 생성 시각을 반환한다. email은 trim 후 소문자로 저장하며 중복 사전 확인과 DB UNIQUE 제약을 둔다.
- 사용자 PK는 애플리케이션에서 생성하는 UUID로 정했다. 계정 ID 외부 노출 및 향후 분산 생성 가능성을 고려했으며, 큰 키 크기와 UUIDv4의 인덱스 locality 비용은 수용한다. UUID가 샤딩 자체를 해결하지는 않는다.
- 회원 기능은 `user/api/controller`, `user/api/dto`, `user/api/exception`, `user/application`, `user/domain`, `user/infrastructure/persistence`, `user/config`로 역할을 나눈다. 예외 처리기는 기능별 API 패키지에 둔다.
- 회원 DB는 PostgreSQL과 Spring Data JPA를 사용하고 schema는 Flyway migration으로 관리한다. Hibernate는 `validate` 모드다. `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`로 연결을 설정하며 비밀번호 해싱은 Spring Security Crypto의 delegating password encoder를 사용한다. 전체 Spring Security 필터, 로그인 및 authorization은 후속이다.
- Spring 애플리케이션은 기존 시작 클래스에 더해 사용자 회원가입 REST API, JPA 저장소, PostgreSQL 설정 및 Flyway 초기 migration을 포함한다. 회원가입은 email/password 입력을 검증하고 비밀번호 해시를 저장한다. 로그인·인증/인가와 사용자-tenant 연결은 아직 구현하지 않는다.
- Python ETL의 이번 확인 기준은 `develop` 커밋 `18a798d26912ccb440cd5cf7e156bc33d50fb293`이다. 기본 deploy 진입점은 Kafka이며 FastAPI 모듈도 유지된다.
- ETL Kafka 기본 topic은 `pipeline-request`와 `pipeline-response`다. 요청은 `job_id`와 `payload`를 포함하고, 응답은 최상위 `job_id`, `status`, `payload`와 플랫폼별 결과를 포함한다.
- ETL은 S3에 Parquet을 저장한다. 현재 성공 결과의 `final_output_path`는 bucket이 빠진 object key다. 현재 key는 `S3_ROOT_PATH / shopping_mall_name / platform / period / filename`이며 같은 key의 기존 Parquet과 병합한다. 프로젝트에서는 가입 시 받은 `shopping_mall_name` 문자열을 tenant 식별자로 사용해 경로도 tenant/platform/기간을 나타내도록 한다.
- ETL 최상위 응답이 `SUCCESS`여도 플랫폼별 결과에 `FAILED`가 있을 수 있으므로 Spring은 두 상태 수준을 모두 해석해야 한다.

### 프로젝트 목표

`AGENTS.md`에 따라 Spring 백엔드는 사용자 REST API, 애플리케이션 데이터의 영속성, Kafka를 통한 ETL 요청·결과 연동, S3 결과 적재 및 저장 후 Kafka 이벤트 발행을 담당한다. ETL과 Spring 사이에서 REST API를 기본 통신으로 사용하지 않는다. 사용자가 확정한 1차 플랫폼은 Ably와 Coupang이며, 첫 수집 범위는 아직 미정이다. RAG, 벡터 검색 및 LLM은 핵심 흐름 이후의 선택 기능이다.

## 현재까지 합의된 흐름

- Spring 사용자 API가 수집 요청과 플랫폼 인증값(Ably token 또는 Coupang cookie)을 받고, ETL Kafka 요청 형식에 맞춰 요청을 발행한다. 인증값은 ETL에 전달해 수집에 사용하며 ETL의 비즈니스 로직은 테넌트 식별에 의존하지 않는다.
- 한 번의 수집 API 요청에 여러 플랫폼의 설정과 인증값을 포함한다. ETL `configs`에서 플랫폼 section 자체가 없으면 수집 대상이 아니며, Spring은 incomplete section과 구분한다. ETL `develop`에서 section은 있지만 필수 내부 설정이 빠진 경우 `ConfigNotAvailableError`가 생겨도 builder가 이를 잡아 경고 후 pipeline을 제외하고 응답 결과를 만들지 않을 수 있다. 따라서 Spring 요청 검증에서 section이 제공된 각 플랫폼의 필수 설정을 확인하거나, ETL이 해당 상태를 명시적 실패 결과로 내도록 계약을 보완해야 한다.
- 회원가입은 우선 사용자 정보만 단순하게 등록한다. `shopping_mall_name` tenant 식별자와 가입자 간 관계는 아직 구현하지 않고 후속 설계로 둔다. tenant를 도입할 때 식별 문자열은 ETL과 동일한 값으로 관리하고, 단독 PK 대신 별도 내부 ID를 둔다. 보안·인증 기능도 후속 작업이다.
- tenant 기능을 도입할 때 `shopping_mall_name`은 1~30자의 소문자 ASCII와 underscore 조합만 허용하고 underscore만으로 된 값은 거부한다. tenant 등록 후 값은 변경하지 않으며 API/DB 검증과 UNIQUE 제약을 적용한다. 현재 단순 회원가입에는 tenant 연결을 구현하지 않는다.
- Spring은 parent와 child가 공유하는 전체 수집 요청 UUID(`job_id`)를 사용하고, DB 행마다 내부 식별자를 둔다. 다만 ETL Kafka 요청의 `job_id`는 각 child 결과를 구분할 수 있도록 child별 고유 UUID(`etl_job_id`)를 보내고, 이를 공유 수집 `job_id` 및 child 행과 연결하는 방안을 권장한다.
- `job_id`는 Kafka 요청/응답 상관관계 용도로만 사용한다. S3 object key에 넣지 않으며, ETL local 실행에서도 job ID를 억지로 만들지 않는다.
- 동일 tenant, 동일 요청 플랫폼 집합, 동일 ETL 실수집 기간의 요청이 이미 등록된 경우에는 새 요청/task 행을 만들지 않고 API에서 중복 요청 오류를 반환하는 방향을 선호한다. 등록 전 조회만으로 동시 요청 race를 막을 수 없으므로 DB의 원자적 제약 또는 동등한 동시성 제어가 필요하다.
- Spring은 상시 실행 consumer로 결과를 처리하고, S3 산출물을 읽어 변환된 리뷰 데이터를 PostgreSQL에 테넌트와 플랫폼 정보와 함께 저장한다. 저장을 포함한 비즈니스 처리가 끝난 뒤 Kafka offset을 commit한다.
- 사용자는 우선 요청 접수 결과를 받고, 이후 요청별 상태 조회 API를 사용하는 방향이다. 저장 후 Kafka 이벤트의 구체 계약은 ETL 요청/응답 계약과 분리해 후속 논의한다.
- 사용자가 현재 ETL 결과를 모두 저장하는 방향을 정했으며, 현행 VReview 데이터용 관계형 테이블과 향후 벡터 저장소는 별도 테이블로 검토한다.

## 부모 요청 및 child 작업 제안 검토

개발자가 제안한 흐름은 사용자 요청(parent)과 누락 구간별 ETL 작업(child)을 구분해 추적하는 방식이다. 다음과 같이 해석한다.

1. API 요청을 받고 parent 요청 UUID를 발급한다. 사용자와 tenant의 관계 연결은 후속 작업으로 둔다.

2. 요청 platform·날짜별로 DB에 리뷰 row가 있는지 확인한다. 진행 중 ETL status는 겹침 차단에 사용하지 않는다. 날짜별 누락 platform 집합이 동일한 인접 날짜는 한 child/record로 묶는다. 같은 구간에서 여러 플랫폼이 공통으로 비어 있으면 함께 요청하고, 일부 플랫폼만 비어 있는 구간에는 그 플랫폼 설정만 포함한다. 누락이 없으면 parent를 즉시 `SUCCESS`로 마친다.
4. child별 ETL 요청을 발행하고 응답의 플랫폼별 결과를 처리한다.
4. 모든 child와 그 안의 플랫폼 결과가 terminal 상태가 된 뒤 parent 결과를 집계한다. 한 플랫폼 실패가 다른 플랫폼 또는 child의 실행을 막지는 않는다.
5. 상태 조회 API는 parent 상태를 반환한다. 별도 리뷰 데이터 GET은 child 구간이 아니라 원 요청 전체의 날짜/시간 범위로 PostgreSQL을 조회한다.

DB에서 parent와 child가 같은 전체 수집 `job_id`를 공유하고 child에 별도의 DB ID와 nullable `parent_id` FK를 두는 것은 타당하다. ETL 메시지의 `job_id`는 응답을 child에 연결하는 상관관계 키이므로 DB의 전체 수집 ID와 별도로 child별 값을 저장하는 방안을 권장한다. 외부 상태 조회는 공유 수집 `job_id`를 사용하고, ETL 응답 라우팅은 child별 상관관계 ID를 사용한다. 이 값은 Kafka 용도이며 S3 key나 ETL local 실행에 전파하지 않는다.

또한 DB·Kafka·S3를 하나의 일반 애플리케이션 트랜잭션으로 원자화할 수는 없다. 구현 시 경계를 나눠야 한다.

- 요청 생성과 Kafka 발행은 transactional outbox로 처리하는 설계를 선택한다. parent/child 상태와 outbox record를 같은 PostgreSQL 트랜잭션으로 저장하고 publisher가 Kafka로 발행한다. Saga는 여러 독립 서비스의 장기 작업과 보상 동작이 필요할 때 검토 대상으로 남긴다. Outbox 재시도도 중복 Kafka record를 만들 수 있으므로 child별 ETL 상관관계 ID와 멱등 처리는 유지한다.
- 응답 처리: S3 읽기와 검증 후, 리뷰 upsert 및 child/parent 상태 변경을 **하나의 DB 트랜잭션**으로 처리한다. 성공 commit 이후 Kafka offset을 commit한다. DB commit 뒤 offset commit이 실패하면 record가 다시 전달될 수 있으므로 child 상태 조건부 갱신과 리뷰 저장 제약으로 멱등성을 보장한다.
- 응답 완료 Kafka 이벤트: 사용자 제안의 “결과 완료 produce”는 DB 트랜잭션 및 Kafka offset commit과 단순히 하나의 원자적 트랜잭션으로 묶이지 않는다. 해당 이벤트는 후순위로 두고, 필요해지면 DB outbox 등 별도 일관성 방식을 결정한다.

parent 상태는 모든 child의 처리가 끝난 뒤 마지막 완료 처리가 집계해 바꾸는 방향으로 합의했다. 여기서 “마지막”은 Kafka 순서상 미리 정해진 consumer가 아니라, child 결과가 어느 순서로 도착하든 parent 잠금을 획득한 뒤 모든 child가 terminal인지 확인하는 처리다. child별 리뷰 upsert, child terminal 상태 변경, parent 상태 집계를 하나의 DB 트랜잭션으로 묶고 parent를 `SELECT ... FOR UPDATE`로 잠그는 방안을 권장한다. child 상태는 `RUNNING`에서 terminal로 조건부 변경해 중복 결과 처리를 식별한다.

이 방식은 마지막 집계만 별도로 실행하는 것보다 오류 복구가 단순하다. DB 트랜잭션이 실패하면 리뷰 저장·child 상태·parent 집계가 함께 rollback되고 consumer offset을 commit하지 않아 record 재전달 후 다시 처리한다. DB commit은 성공했지만 offset commit이 실패해 재전달되면 child가 이미 terminal인지 확인해 리뷰 변경과 집계를 중복 적용하지 않고, parent 집계가 빠져 있으면 같은 트랜잭션에서 재계산한 뒤 offset을 commit한다. 매 child 처리의 끝에서 parent 집계를 재확인하므로 특정 consumer 하나에 최종 상태 변경 책임이 고정되지 않는다.

DB 접속 장애 등으로 재시도를 소진한 상황은 별도다. DB를 쓸 수 없는 동안에는 child나 parent를 `FAILED`로 기록했다고 간주할 수 없다. 원본 Kafka record를 안전하게 보존하는 DLT/복구 consumer 또는 durable retry queue를 정하고, 상태 테이블에서 오래 `RUNNING`인 요청을 찾아 재처리/운영 조치하는 reconciliation 절차가 필요하다. 자동 최종 실패 처리 시점, DLT 보존 및 재처리 정책은 미결이다.

child 또는 요청 대상 플랫폼 중 하나라도 최종 실패하면 parent는 `FAILED`가 된다. 실패는 다른 child/플랫폼 처리를 중단시키지 않는다. parent는 모든 child와 플랫폼 처리가 끝날 때까지 `RUNNING`을 유지하고, 마지막 완료 처리에서 결과를 집계한다. 부분 성공도 parent 최종 상태는 `FAILED`로 표현한다. retry 소진/DLT 및 DB 장애 이후 복구 절차는 미결이다.

단일 task 테이블에 DB 행 ID, parent/child를 구분하는 `task_type`, 전체 수집 UUID `job_id`, child의 nullable `parent_id`, ETL 응답 상관관계용 child별 고유 ID, 요청/실제 수집 구간 및 전체 상태를 두는 모델은 가능하다. parent와 child는 전체 수집 `job_id`를 공유하고 child마다 별도 행 ID와 `parent_id`를 가진다. ETL Kafka payload에는 child별 고유 상관관계 ID를 ETL의 `job_id` 필드로 전달해야 응답을 child에 연결할 수 있다. 이 Kafka ID는 S3 key에 쓰이지 않으며 ETL local 실행에 필요하지 않다. child 단위는 하나의 누락 연속 구간이며, 그 구간에서 필요한 여러 플랫폼 설정을 한 ETL 요청에 포함할 수 있다. ETL 응답의 플랫폼별 상태와 output path를 task 테이블의 JSON으로 둘지, `(task_id, platform)` 키의 별도 task-platform-result 테이블로 둘지는 미결이다.

ETL은 최상위 job 상태와 플랫폼별 결과 상태를 모두 반환하므로 parent 집계는 두 수준을 모두 해석한다. 요청 대상 플랫폼 결과 중 하나라도 `FAILED`이거나 ETL 최상위 status가 `FAILED`이면 parent는 최종 `FAILED`다. 성공한 플랫폼의 결과 저장은 계속 처리하되 parent를 `PARTIAL_SUCCESS`로 구분하지 않는다. 요청 section이 없는 플랫폼은 미요청이므로 응답 결과에 없어도 오류가 아니다. section은 있으나 설정이 불완전하면 현재 ETL builder가 결과 없이 pipeline을 제외할 수 있어 Spring 사전 검증 또는 ETL 계약 보완이 필요하다. 실행 중 만들어진 `SKIPPED`를 실패로 취급할지는 구현 계약에서 확정한다.

## 중복 수집 API 요청

개발자는 같은 tenant 식별자, 대상 platform, ETL 실수집 기간의 요청이 이미 있으면 새 parent/child 행을 만들지 않고 API에서 중복 요청 오류를 반환하는 방식을 선호한다. 이 방향은 S3 key에 job ID를 넣지 않고도 동일한 요청의 반복 발행을 줄인다.

- 비교 기준은 원본 시각 범위보다 ETL에 실제 전달될 날짜 범위(`00:00`~`23:59`)를 사용하고, platform 집합은 정렬/정규화한다. 요청 fingerprint는 `shopping_mall_name + target platform set + normalized start/end`로 만들 수 있으며 token/cookie 같은 비밀값은 포함하거나 저장하지 않는다.
- 동일 fingerprint 요청의 pre-check에서 중복을 발견하면 `409 Conflict` 등 명시적인 중복 오류를 반환하고 task 행은 생성하지 않는 방향을 선호한다. 응답에 기존 job ID/status를 포함할지는 API 계약에서 확정한다.
- 사전 조회만으로는 두 동시 요청이 모두 “없음”을 읽고 삽입하는 race를 막지 못한다. task row를 만들지 않는 정책을 지키려면 DB unique key/advisory lock 등 원자적 claim이 필요하며, 동시 요청에서 제약 위반을 API 중복 오류로 변환하는 흐름을 설계한다.
- 이전 요청이 `FAILED`이면 같은 요청의 재요청을 허용하지 않고 요청 실패로 처리한다. `SUCCESS`인 동일 요청의 중복 응답 세부 형식은 미결이다.
- 완전히 동일한 요청 범위의 처리 중복 여부를 status 테이블로 차단하지 않는다. 요청을 받아 DB에 이미 저장된 날짜를 조회하고, 누락 날짜가 있으면 수집한다. 리뷰 테이블의 유일 키/upsert로 저장 중복을 방어한다. 이는 S3 동시 쓰기 경합을 해결하지 않는다.
- 부분 중복 요청(예: 1~10일 처리 중 5~15일 요청)은 진행 중 status로 막지 않는다. 두 요청을 독립 처리하고 DB 저장 결과를 기준으로 멱등성을 보장한다. 동일 날짜별 필요한 플랫폼 집합이 같은 인접 날짜는 하나의 child/record로 묶고, 일부 플랫폼만 누락된 날짜 구간에는 해당 플랫폼 설정만 포함한다.

## 검토 중인 수집 범위 및 상태 추적 설계

아래는 구현 확정이 아니라 설계 검토안이다.

- 사용자는 원 요청의 정확한 시작/종료 일시를 보존하되 실제 ETL 요청은 경계 날짜 전체(`00:00`~`23:59`)로 확장하기로 결정했다. 이미 수집된 날짜를 판별해 누락된 **연속 구간별**로 child를 생성한다. 리뷰 row가 하나라도 있는 날짜는 수집된 것으로 보고, 리뷰가 없는 날짜는 빈 결과인지 미수집인지 구별하지 않고 재수집한다. 빈 날짜를 다음 요청에서 건너뛰기 위한 coverage 저장은 추가하지 않는 방향이다.
- row 존재 기반 판정은 과거 부분 수집이 있었는데도 날짜 전체가 수집된 것으로 오인할 수 있다. 일 단위 정규화 요청이 항상 성공적으로 완료되고 DB 저장까지 끝난다는 전제가 필요하다. 이 위험은 현재 단순 운영 방침에서 수용한다.
- 현재 ETL 요청은 한 개의 연속된 시작/종료 구간을 표현한다. 누락 기간을 연속 구간들로 나누고 각 연속 구간마다 child 하나를 만들어 별도 ETL record를 발행한다. child는 개별 날짜마다 만들지 않는다. 각 응답은 child별 ETL 상관관계 ID를 통해 공유 수집 `job_id`에 연결한다.
- 수집은 요청한 경계 날짜의 하루 전체를 대상으로 하며 원 요청의 정확한 시각은 보존한다. 리뷰 데이터 GET은 child 구간이 아니라 DB에서 원래 요청한 전체 범위를 조회하고, 요청의 시작·종료 시각으로 필터링한다.
- 과거 날짜의 리뷰가 늦게 등록·수정될 수 있으므로 완료 구간을 영구히 건너뛰면 최신 데이터가 누락될 수 있다. 재수집/강제 갱신 또는 최근 N일 lookback 정책이 필요하지만 기간과 동작은 미결이다.
- 서로 다른 요청이 같은 누락 구간을 계산하는 등 exact duplicate 판정 범위를 벗어난 경우 중복 ETL 실행을 허용한다. 구간 claim/잠금은 두지 않고 리뷰의 복합 UNIQUE/upsert와 변경 감사로 DB 정합성을 관리한다. 이는 S3의 동시 read-modify-write 경합까지 해결하지 않는다.
- S3 key에 job ID를 포함하지 않는 것으로 결정했다. 현행 `S3_ROOT_PATH / shopping_mall_name / platform / period / filename` 구조를 유지하며, ETL local 실행에 job ID를 요구하지 않는다. 같은 key의 저장은 기존 Parquet과 병합되고 `overwrite=False`라 동일 review ID의 기존 행이 우선한다. 따라서 같은 리뷰의 수정 내용이 Spring까지 전달되지 않을 수 있으며, 별도 요청이 같은 key를 동시에 읽고 병합·업로드하면 한쪽 변경이 유실될 수 있다. 정확히 같은 범위의 API 중복 차단은 이 경합을 일부 줄이지만, 부분/플랫폼 집합 중복은 해결하지 않는다. 동시 S3 쓰기 처리와 변경 리뷰 전달 정책은 미결이며 ETL 담당자와 계약을 정한다.

## 식별자 및 데이터 모델 검토

- 사용자는 `(shopping_mall_name, platform, review_id)`를 리뷰 중복 판정의 유일 키로 사용하기로 했다. 물리 PK는 이 복합 PK로 만들거나 surrogate PK와 이 세 컬럼의 UNIQUE 제약을 함께 둔다. ETL review ID의 남은 충돌 위험은 수용한다. 중복 키로 기존 내용이 바뀌면 변경 전/후 리뷰 내용을 감사 기록으로 남긴다. 이 기록은 같은 키의 내용 변화를 보여주며 원본 ID 없이는 실제 수정과 hash 충돌을 구분하지 않는다. 감사 테이블 접근·보존 정책과 충돌 시 update 동작은 구현 전에 정한다.
- 현재 export 결과에는 플랫폼 원본 리뷰 ID가 별도 필드로 보존되지 않는다. 현 계획은 ETL review ID와 `(shopping_mall_name, platform)` 조합을 사용하며 원본 ID 추가를 요구하지 않는다.
- `shopping_mall_name`은 tenant 식별 문자열로 Java `String`으로 다룬다. 1~30자의 소문자 ASCII와 underscore만 허용하고 underscore만으로 된 값은 거부하며 가입 후 변경하지 않는다. tenant 단독 PK는 피하고 별도 내부 ID 및 UNIQUE 제약을 둔다. 회원과 tenant의 관계는 후속 작업으로 미룬다.
- tenant 이름의 UNIQUE 제약은 같은 문자열의 중복 가입만 막는다. 서로 다른 이름으로 같은 실제 쇼핑몰을 등록하는 alias 문제는 해결하지 못한다. 이메일 인증이나 rate limit은 자동 가입 남용을 줄여도 쇼핑몰 소유 확인을 증명하지 않는다. 선택지로는 초기에는 관리자 발급/초대형 가입, 플랫폼이 제공하는 안정적인 판매자·스토어 ID 및 소유 확인, 또는 사용자 인증 후 별도 상점 연결 절차가 있다. 첫 구현에서 어떤 방식을 쓸지와 alias 간 데이터 중복 방지 필요성은 미결이다.
- 비동기 요청 조회의 원본은 Kafka record가 아니라 Spring DB에 둔다. 사용자는 상태 조회 API와 실제 리뷰 데이터 조회 API를 별도로 두기로 했다. 단일 상태 테이블에서 task type으로 parent/child를 구분하고 child의 `parent_id`를 optional FK로 두는 방안이 제안됐다. 원문 credential은 저장하거나 로그에 남기지 않는다.
- Ably 로그인 redirect는 공식 OAuth/연동 지원 여부를 먼저 확인해야 한다. 브라우저 localStorage에서 인증값을 추출하는 흐름은 전제로 삼지 않는다. MVP에서 사용자가 credential을 매 요청 전달한다면 TLS, 로그 마스킹, 보관 금지, Kafka 접근 통제를 적용하고, 장기적으로 공식 인증 흐름 또는 암호화된 credential 보관을 검토한다.
- 현재 export가 VReview 하나이므로 첫 테이블은 해당 관계형 스키마를 기준으로 할 수 있다. 이후 export마다 별도 테이블, 공통 컬럼+JSONB 확장, 공통 base+export별 상세 테이블이 대안이다. PostgreSQL과 vector 저장은 공존 가능하며 별도 NoSQL 도입은 현재 필수 조건이 아니다. RAG 확정 전 vector 모델·차원·확장 선택은 보류한다.

## 데이터베이스 인덱스 및 리뷰 변경 감사 제안

아래는 현재 예상 조회·갱신 패턴에 맞춘 인덱스 초안이다. 실제 테이블/컬럼명과 쿼리가 확정된 뒤 migration에 반영하고, 대표 데이터로 `EXPLAIN (ANALYZE, BUFFERS)`를 확인한다. 인덱스는 저장 비용과 갱신 비용이 있으므로 조회 패턴에 필요한 것만 둔다.

| 대상 | 권장 제약/인덱스 | 목적 / 조건 |
|---|---|---|
| tenant | 내부 surrogate ID PK와 `shopping_mall_name` UNIQUE | 회원가입 중복 차단. 실제 tenant identifier는 동적 문자열이며 enum이 아님 |
| users | PK, 정규화한 로그인 식별자(예: email)의 UNIQUE | 회원 식별·로그인. 실제 로그인 식별자는 미결 |
| tenant membership | `(user_id, tenant_pk)` UNIQUE 또는 PK와 반대 방향 조회용 인덱스 | 사용자에서 tenant를 찾고 tenant 멤버를 조회. 사용자-tenant 관계 확정 후 설계 |
| parent/child task | parent 행의 `(shopping_mall_name, job_id)` partial UNIQUE (`task_type=PARENT`); 중복 요청 fingerprint/claim의 원자적 UNIQUE 또는 동등 제어 검토 | tenant 범위 상태 조회와 exact duplicate 차단 |
| parent/child task | child ETL ID의 UNIQUE (값이 있는 child row만) | Kafka 응답을 child에 고유하게 매핑 |
| parent/child task | `(parent_id, status)` | parent child 집계, 미완료/실패 child 확인. `parent_id` FK 인덱스 역할도 겸함 |
| child platform result (선택) | `(task_id, platform)` PK/UNIQUE; 실제 운영 검색이 필요하면 `(platform, status, task_id)` | 한 child의 여러 플랫폼 결과·경로·상태. task JSON에 보관하면 별도 테이블/인덱스 불필요 |
| review | UNIQUE `(shopping_mall_name, platform, review_id)`; 물리 PK는 복합형 또는 surrogate형 | 사용자가 선택한 중복 판정 키와 upsert 충돌 대상 |
| review | `(shopping_mall_name, platform, review_created_at, review_id)` B-tree | 기간별 수집 판정과 리뷰 GET의 정렬·페이지네이션. 실제 시간 컬럼/시간대 확정 필요 |
| outbox (권장) | 미발행 row partial index `(created_at, id) WHERE published_at IS NULL`; event ID UNIQUE | 대기 이벤트 polling 및 중복 생성 방지. outbox 채택 시 설계 |
| review change audit (검토) | `(shopping_mall_name, platform, review_id, changed_at DESC)`; 필요 시 `job_id` 인덱스 | 리뷰 변경 이력 조회. 전용 감사 테이블을 만들 경우 적용 검토 |
| vector table (후속) | vector 검색용 인덱스는 미리 만들지 않음 | 차원, 거리 연산자, 데이터량 및 검색 방식을 정한 뒤 적합한 인덱스 선택 |

UNIQUE `(shopping_mall_name, platform, review_id)`는 날짜 조회를 효율화하지 않으므로 기간 조회 인덱스가 별도로 필요하다. PostgreSQL은 FK 컬럼에 자동 인덱스를 만들지 않으므로 `parent_id`처럼 자주 join/filter하는 FK는 별도 인덱스가 필요하다. task `status` 단독 인덱스는 선택도가 낮을 수 있으므로 `(parent_id,status)` 등 실제 쿼리와 함께 정한다.

중복 키로 기존 리뷰 내용이 변경될 때 이전 값과 새 값을 기록하겠다는 방향이 제시됐다. 일반 애플리케이션 로그에 전체 리뷰 본문을 남기면 개인정보·보존기간·접근권한 문제가 커질 수 있으므로, `job_id`, 리뷰 키, 변경 시각, 변경 전/후 내용을 제한된 접근의 전용 감사 테이블(예: JSONB snapshot)에 기록하는 방안을 권장한다. 감사 기록은 리뷰 upsert와 같은 DB 트랜잭션에서 저장하고, 로그에는 감사 row ID와 변경 요약만 남기는 편이 안전하다. 전체 본문 보존 여부, 보존기간 및 필드 마스킹은 추가 결정이 필요하다.

## 단계별 로드맵

| 단계 | 목적 및 작업 | 완료 기준 / 다음 단계 진입 조건 |
|---|---|---|
| 0. 저장소 기반 | 초기 구조, 컨벤션, `main`/`develop` 및 PR 흐름 준비 | 완료. 현재 계획은 `develop`에서 진행 |
| 1. 첫 사용자 흐름과 메시지 계약 | 사용자가 수집을 요청하고 backend가 Kafka로 ETL 요청을 발행한 뒤 결과를 받아 저장하는 첫 흐름의 계약 정리 | Kafka 요청/응답 예시, job 상관관계, S3 객체 형식 및 실패 동작을 문서화하고 개발자 승인 |
| 2. Spring 사용자 API 및 애플리케이션 경계 | 첫 승인된 사용 사례에 필요한 Controller/API 모델, 입력 검증 및 애플리케이션 서비스 경계를 구성 | 사용자 API 계약과 오류 응답 검증. 패키지 구조는 기능 범위에 맞춰 승인 |
| 3. PostgreSQL 영속성 | 승인된 리뷰 데이터 모델, 식별자·중복 기준, 트랜잭션 경계 및 스키마 변경 절차 구현 | 저장·조회·중복·실패 동작 테스트 통과 |
| 4. Kafka ETL 연동 및 S3 결과 적재 | 요청 발행, ETL 결과 소비, S3 객체 획득·검증 및 DB 저장 연결 | 성공, 건너뜀, 실패, 중복·재처리, S3 접근/파일 오류 흐름 검증 |
| 5. 저장 후 Kafka 이벤트 | ETL 요청/응답 연동과 구별되는 저장 완료 후 이벤트 발행 구현 | 이벤트 스키마, 발행 시점, 실패 복구 및 중복 처리 정책 승인·검증 |
| 6. 통합·운영 준비 | PostgreSQL, ETL, S3, Kafka를 묶은 통합 검증, 환경 설정 및 실행 문서 정리 | 재현 가능한 로컬/통합 환경과 배포 점검 절차 준비 |
| 7. 선택 기능 평가 | 핵심 수집·저장 흐름 안정화 후 RAG, 벡터 검색, LLM 필요성 검토 | 사용자 요구, 비용, 데이터 관리 및 운영 복잡도를 비교해 별도 승인 |

각 단계는 하나 이상의 작은 Issue/PR로 나눈다. 단계 완료를 위해 불필요한 추상화나 모든 미래 기능의 기반을 미리 구현하지 않는다.

## 첫 작업 단위: 회원가입 기반과 이후 수집 계약

현재 첫 작업은 사용자 회원가입 및 PostgreSQL 저장 기반이다. 수집 기능 구현에 앞서 Kafka 메시지·리뷰 데이터 모델·S3 파일 계약의 미결 사항을 별도로 확정한다. Python ETL 코드는 개발자가 직접 수정한다.

### 정리할 항목

1. **첫 수집 범위**: 현재 지원 플랫폼은 Ably와 Coupang이나, 첫 사용자 시나리오, 쇼핑몰 입력 단위 및 기간 제한은 미정이다.
2. **회원·테넌트 인증**: 회원가입은 우선 단순 사용자 등록으로 구현하고 사용자-tenant 관계는 후속 작업으로 둔다. 로그인·인증/인가는 별도 작업으로 둔다.
3. **수집 coverage**: 정확한 원 요청 시각과 ETL 일 단위 범위 저장, 리뷰 row 존재 판정의 한계, 늦게 도착한 리뷰 재수집, 동시 요청 처리 및 잠금 전략을 결정한다. child 단위는 누락 연속 구간으로 정했다.
4. **요청/job 상태 모델**: DB 공유 수집 `job_id`, DB 행 ID/`parent_id`, ETL child 상관관계 ID, 날짜별 누락 플랫폼 집합으로 묶는 child 단위, 상태값/전이, parent 집계 규칙, 재시도 금지 및 최종 실패·상태 보존 정책을 정한다.
5. **데이터 식별·스키마**: 복합 유일 키의 물리 PK 적용 여부, 충돌 시 감사·갱신 동작, 미래 export 스키마 확장 방식을 결정한다.
6. **Kafka/S3 계약**: 기존 topic 및 DTO 필드 호환, Spring consumer group, record key, 재전달 멱등 처리, 객체 key·동시 쓰기·Parquet 스키마·보존 정책·권한을 ETL 담당자와 합의한다.
7. **저장 후 이벤트**: 저장 대상과 최소 식별 필드, Kafka 소비자가 필요로 하는 이벤트 시점·데이터. 사용자가 후순위로 두었으므로 핵심 수집·저장 이후 별도 결정한다.

### 완료 조건

- 첫 사용 사례의 수용 조건이 예시 요청/응답과 함께 기록됨.
- ETL과 S3 사이의 payload/객체 형식과 필드별 필수 여부가 확인되거나, 미확정 부분에 담당자와 확인 방법이 지정됨.
- 저장 데이터의 식별·중복 처리 및 Kafka 이벤트 요구가 합의되거나 별도 결정 Issue로 분리됨.
- Kafka 메시지 계약, 데이터 모델, 의존성 또는 외부 시스템 선택에 대한 개발자 승인이 이뤄짐.
- 이 완료 조건 전에는 사용자 API 경로, DB 스키마, 메시지 스키마 또는 ETL 재시도 정책을 임의로 구현하지 않음.

## 이후 구현 단위의 기본 흐름

1. 위 계약 승인 후 한 번에 검토 가능한 사용자 기능 Issue를 연다.
2. 최신 `develop`에서 Issue 전용 브랜치를 만든다.
3. 승인된 범위에서 구현·테스트하고 필요한 명세를 함께 갱신한다.
4. `develop` 대상 PR을 열고 변경점, 테스트 결과, 위험 및 `Related Issue`를 기록한다.
5. 검토·승인·병합 후 로컬 `develop`을 fast-forward pull하고 다음 단위로 이동한다.

브랜치·커밋·PR 승인 절차의 세부 형식은 `CONVENTIONS.md`를 따른다.

## 미결정 사항

- 첫 수직 기능의 사용자 REST API 범위와 API 응답이 작업 접수 또는 완료를 뜻하는지.
- Spring 패키지 구조를 계층별 또는 기능별로 둘지.
- 리뷰 PostgreSQL 모델, 리뷰 식별·중복 기준. 사용자 테이블은 JPA와 Flyway migration을 사용한다.
- Kafka Java 의존성 및 클라이언트 선택, broker/TLS/SASL 설정, topic 환경별 운영 규칙.
- Kafka 요청/응답 key, parent/child 상관관계 ID, consumer group, ack/commit, timeout, 재시도, 중복 처리 및 DLT 복구 정책.
- S3 자격 증명, Parquet schema 및 보존·정리 정책, 그리고 같은 key를 재사용하는 ETL 동작을 요청별 S3 객체로 바꿀지 여부.
- 결과 저장 후 Kafka 이벤트의 스키마와 PostgreSQL 저장-발행 일관성(예: 직접 발행, outbox 등)의 대안 선택.
- `main` 브랜치의 릴리스/배포 역할, PR 필수 검사와 브랜치 보호 정책.

이 항목들은 관련 Issue에서 근거와 대안을 제시하고 개발자와 합의한 뒤 구현한다.
