# Backend Conventions

이 문서는 `review-data-backend`의 초기 개발 컨벤션입니다.
프로젝트 진행 중 지속적인 갱신 예정입니다.



## 1. 기본 원칙

- 이 문서는 Java/Spring 백엔드인 `review-data-backend`에 적용합니다.
- Python ETL 프로젝트는 연동 계약과 기존 동작을 확인하기 위한 참고 자료로 활용합니다. Python의 코딩 규칙이나 구현 방식을 Spring에 그대로 적용하지 않습니다.
- 개발자가 승인한 요구사항과 설계 결정을 우선합니다.
- `AGENTS.md`는 프로젝트 목표, 에이전트의 자율성 및 승인 기준을 정의하고, 해당 `CONVENTIONS.md` 문서는 구체적인 코드 작성 규칙 및 명세를 정의합니다.
- 기존 코드와 이 문서의 규칙이 충돌하면 먼저 원인과 영향 범위를 확인합니다. 중요한 설계 변경은 개발자의 사전 승인을 받습니다.
- 아직 구현되지 않은 기능의 세부 설계를 미리 확정하지 않습니다.
- 모든 작업은 이슈를 만들고 작업 내용을 해당 이슈에 기록합니다. 작업 결과는 PR로 검토합니다. 이슈·브랜치·커밋·PR 형식과 절차는 §14를 따릅니다.
- GitHub 작업은 `review_data_backend` 저장소에 한정합니다. ETL 저장소는 규칙과 연동 계약을 확인하는 참고 자료로만 사용하며 수정하지 않습니다.



## 2. 기술 스택 및 빌드 툴

- Java toolchain: 21
- 빌드 도구: Gradle
- 빌드 스크립트: Groovy DSL
- Spring Boot 및 Gradle 플러그인 버전은 `build.gradle`을 기준으로 확인합니다.
- Gradle Wrapper가 저장소에 포함되어 있습니다.
- 테스트는 JUnit Platform을 사용합니다.
- 기본 애플리케이션 설정 파일은 `src/main/resources/application.yaml`입니다.

### 기본 컨벤션

- 빌드와 테스트는 저장소의 Gradle Wrapper를 사용합니다.
  - Windows: `gradlew.bat test`
  - macOS/Linux: `./gradlew test`
- 기존 Gradle Groovy DSL을 유지합니다.
- Java, Spring Boot, 플러그인 또는 라이브러리의 버전을 변경할 때는 변경 이유와 영향을 검토합니다.
- 새 의존성을 추가할 때는 필요한 기능, 대안, 유지보수·보안·운영 영향을 설명하고 필요한 승인을 받습니다.
- 실제 버전과 설정을 확인할 때는 이 문서의 설명보다 `build.gradle`, `settings.gradle`, Gradle Wrapper 설정을 우선합니다.



## 3. 패키지 및 구조

- 기본 패키지는 `dev.reviewdata.backend`입니다.
- Spring Boot 시작 클래스는 기본 패키지 아래에 있습니다.
- Controller, Service, Repository, Domain, DTO 등의 구체적인 패키지 구조는 아직 확립되지 않았습니다.

### 기본 컨벤션

- 신규 Spring 컴포넌트는 별도 합의가 없다면 `dev.reviewdata.backend` 하위에 둡니다.
- API 표현, 업무 규칙, 데이터 접근, 외부 시스템 통신의 책임을 한 클래스에 무분별하게 섞지 않습니다.
- 하나의 책임을 명확히 하되, 불필요한 인터페이스나 추상화 계층을 추가하지 않습니다.
- 패키지 구조를 새로 정할 때는 다음 선택지를 비교합니다.
  - **계층별 구조**: Controller, Service, Repository 등 기술 계층을 기준으로 구성합니다. 계층을 찾기 쉽지만 하나의 기능에 관련된 코드가 여러 패키지에 분산될 수 있습니다.
  - **기능별 구조**: 리뷰 등 기능을 기준으로 구성하고 필요한 계층을 내부에 배치합니다. 기능 응집도를 높일 수 있지만 기능 간 의존 규칙을 정해야 합니다.
- 첫 기능의 요구사항과 예상 확장 범위를 바탕으로 구조를 제안하고, 프로젝트 전반에 영향을 주는 선택은 개발자 승인 후 적용합니다.



## 4. 명명 규칙 및 코드 형식

### 기본 컨벤션

- 패키지명: 소문자
- 클래스·인터페이스·enum: `UpperCamelCase`
- 메서드·변수·매개변수: `lowerCamelCase`
- 상수: 상수로 선언할 의미가 명확한 경우 `UPPER_SNAKE_CASE`
- 테스트 클래스: `<대상>Test` 형식 사용
- 이름은 역할과 의미를 명확히 드러내도록 작성합니다.
- `Util`, `Manager`, `Common`, `Data` 처럼 범위가 지나치게 넓은 이름은 더 구체적인 이름을 쓸 수 없는 경우에만 사용합니다.
- 같은 개념 및 용어에는 프로젝트 전체에서 일관된 용어를 사용합니다.
- 주석, docstring 과 같은 설명 및 문서의 경우에도 통일성 있는 규칙을 사용합니다.
- 기존 프로젝트에 포매터나 정적 분석 설정이 있다면 이를 우선합니다. 새로운 도구를 도입하려면 별도 검토가 필요합니다.



## 5. DTO, 사용자 API 및 Kafka 계약

### ETL 저장소 기준

Python ETL 연동 정보를 갱신할 때는 저장소 `https://github.com/JoHyungJun/review_data_etl_pipeline`의 최신 `develop` 코드를 기준으로 확인하고, 조사 시점의 커밋을 기록합니다. ETL의 Python 구현 관행을 Spring 코드 규칙으로 가져오지는 않습니다.

현재 확인 기준은 ETL `develop` 커밋 `04c9c9ab415d0e59325fa4dec7588330c6ebae90`입니다.

- 배포 기본 진입점은 `APP_ENV=deploy`일 때 `DeployKafkaApplication`을 실행합니다.
- 코드 구조는 `entry`가 실행 환경과 API/Kafka 진입 어댑터를 구성하고, `domain`이 플랫폼별 pipeline, `process`가 ingest/preprocess/postprocess/finalize 동작, `core`가 공통 추상화·설정·저장소·bootstrap을 제공하며, `factory`가 설정에 따라 pipeline을 조립하는 형태입니다. `util`, `config`, `error`가 횡단 지원을 담당합니다.
- `entry/deploy/module/kafka`에는 Kafka 애플리케이션, runner, DTO, config, adapter가 있고, `entry/deploy/module/api`에는 FastAPI 객체, runner, router, DTO/adapter가 남아 있습니다. 현재 공통 `entry.application`의 deploy 분기는 Kafka 실행으로 연결됩니다.
- Kafka 요청 topic은 `pipeline-request`, 응답 topic은 `pipeline-response`이며 ETL consumer group은 `pipeline-group_id`입니다. 이 값들은 ETL 코드의 상수이며 Spring 설정과 일치시켜야 합니다.
- Kafka 값은 UTF-8 JSON 문자열입니다. 요청 DTO는 `job_id`와 `payload`를 가지며, payload는 `common_config`와 섹션별 `configs`를 포함합니다.
- `common_config` 필드는 `shopping_mall_name`, `export_id`, `start_date`, `start_time`, `end_date`, `end_time`입니다. 테스트 JSON에서 날짜는 `YYYY-MM-DD`, 시간은 `HH:MM:SS`로 확인됩니다.
- 성공 응답은 `job_id`, 최상위 `status=SUCCESS`, `payload`를 포함합니다. 실패 응답은 `job_id`, 최상위 `status=FAILED`, `payload.message`를 포함합니다. 성공 payload의 플랫폼 결과 상태는 `SUCCESS`, `SKIPPED`, `FAILED`입니다.
- ETL 배포 pipeline은 최종 산출물을 S3 저장소에 Parquet으로 기록합니다. `S3_BUCKET_NAME`, `S3_ROOT_PATH`는 ETL 저장 설정이고, `S3_SENTIMENT_MODEL_URI`는 별도의 모델 bootstrap 입력입니다.
- 현 코드의 성공 결과 `final_output_path`는 `pipeline.get_final_output_path()` 문자열입니다. S3 SaveSpec의 `get_full_path()`는 bucket 없는 object key를 만들고 S3 저장소는 bucket/key를 분리해 사용합니다. 따라서 현재 응답값을 full `s3://bucket/key` URI라고 간주하지 않습니다.
- FastAPI 배포 모듈은 유지되어 있으나 `src/entry/application.py`의 deploy 경로는 Kafka 애플리케이션을 실행합니다. FastAPI는 현재 Spring-ETL 간 기본 연동 경로가 아닙니다.

### Kafka 및 ETL 연동 규칙

- Spring은 수집 요청을 Kafka 요청 topic에 발행하고 ETL 결과 topic을 구독하는 방향입니다. ETL의 현재 요청/응답 JSON은 참고 기준이며, Spring DTO와 필드 호환성을 계약 테스트로 확인합니다.
- `job_id`는 ETL 응답에서 요청과 결과를 연결하는 식별자입니다. Spring 요청 발행과 결과 수신 사이에서 이를 보존하고, 누락·중복·알 수 없는 ID의 처리는 구현 계약에서 명시합니다.
- 현재 ETL 코드의 `final_output_path`와 S3 bucket/key 정책은 완전히 합의된 Spring 계약으로 취급하지 않습니다. 환경변수 bucket과 결과 메시지 값(key 또는 URI)의 조합 방식을 통합 전에 확정합니다.
- ETL이 S3에 기록하는 포맷은 현 설정상 Parquet입니다. 열 스키마, 객체 key 규칙, 파일 크기·분할 및 Spring 측 읽기 라이브러리는 계약 확인 후 구현합니다.
- ETL의 Kafka runner 테스트는 로컬 `localhost:9092` broker에 테스트 topic을 만들고 요청/응답을 확인하며, broker 접속이 안 되면 해당 테스트를 skip하도록 작성되어 있습니다. 이는 ETL 테스트 방식에 대한 관찰이며 Spring 테스트 환경 선택을 뜻하지 않습니다.
- Kafka topic 이름은 ETL 코드에서 확인한 기본값을 Spring 설정에 반영할 수 있지만, 양쪽에서 설정 가능 여부와 환경별 topic 운영 규칙은 별도 결정 사항입니다.
- ETL API 응답을 Spring 사용자 API 응답에 그대로 노출하지 않습니다. Spring 사용자 REST API가 제공될 경우 그 계약은 별도로 정의합니다.

### 기본 컨벤션

- 외부 메시지 DTO, 사용자 REST API DTO 및 내부 도메인 모델은 역할이 다르면 분리합니다.
- 메시지 계약에는 topic, key, payload schema, 필수/nullable 필드, 직렬화, 상태, 오류, 상관관계 ID 및 호환성 규칙을 기록합니다.
- JSON 직렬화/역직렬화는 실제 payload 예시와 계약 테스트로 검증합니다.
- API 또는 메시지 계약 변경은 producer와 consumer 양쪽 영향 및 호환성을 검토한 뒤 진행합니다.



## 6. 예외 처리와 입력 검증

### 기본 컨벤션

- 예외는 오류를 이해하고 적절히 처리할 수 있는 경계에서 처리합니다.
- 문제를 숨기는 빈 `catch` 블록이나 근거 없는 기본값 대체를 사용하지 않습니다.
- 예외를 다시 던질 때는 원인과 stack trace 가 불필요하게 유실되지 않도록 합니다.
- 사용자에게 반환하는 오류 메시지에 내부 경로, 비밀값, 인증 정보 또는 stack trace 를 노출하지 않습니다.
- 외부 입력은 적절한 경계에서 검증하고, 업무 규칙에 필요한 검증은 해당 규칙을 담당하는 계층에서도 보장합니다.
- 같은 검증을 여러 계층에 불필요하게 중복 구현하지 않습니다.
- 외부 시스템 오류를 처리할 때는 재시도 가능성과 중복 실행의 위험을 함께 고려합니다.
- 공통 예외 계층, 사용자 HTTP 오류 응답 및 Kafka 실패 메시지 처리는 각 경계의 계약을 정할 때 결정합니다.
- 커스텀 예외 클래스를 활용할 수 있으며, 예외 메세지에 개발자가 명확히 이해할 수 있도록 정보를 담아야 합니다.



## 7. 테스트

### 기본 컨벤션

- 새로운 동작이나 버그 수정에는 요구사항 또는 수정 내용을 검증하는 테스트를 추가합니다.
- 테스트 이름은 구현 세부사항보다 관찰 가능한 동작이나 조건을 설명하도록 작성합니다.
- 순수한 업무 로직은 가능한 경우 Spring 컨텍스트를 띄우지 않는 테스트로 검증합니다.
- Spring 컨텍스트, 웹 계층, 데이터베이스 또는 외부 시스템의 실제 연동이 필요하면 목적에 맞는 통합 테스트를 사용합니다.
- 테스트가 실제 외부 서비스나 공유 환경에 의도치 않은 요청을 보내거나 데이터를 변경하지 않도록 합니다.
- 테스트가 실행되지 않았다면 성공한 것으로 보고하지 않습니다. 실행한 명령과 결과, 실행하지 못한 검증을 구분합니다.
- 최소한 관련 테스트를 수행하고, 변경 범위에 따라 전체 테스트 및 Gradle 빌드를 수행합니다.
- DB·Kafka 테스트 전략, 테스트 컨테이너 사용 여부 및 외부 의존성 격리 방식은 실제 통합 기능에 맞춰 결정합니다.



## 8. 설정과 환경변수

### 기본 컨벤션

- 환경별로 달라지는 설정은 코드에 하드코딩하지 않습니다.
- 비밀번호, API token, private key 등 비밀값을 저장소에 커밋하지 않으며, `.gitignore` 을 활용할 수 있습니다.
- 예제 설정에는 실제 비밀값 대신 설명 가능한 placeholder 를 사용합니다.
- 환경변수 이름은 별도 합의가 없다면 `UPPER_SNAKE_CASE` 를 사용합니다.
- ETL Kafka 배포에서 확인된 설정명은 `KAFKA_BOOTSTRAP_SERVERS`, `S3_BUCKET_NAME`, `S3_ROOT_PATH`, `S3_SENTIMENT_MODEL_URI`입니다. Spring 측 변수명은 별도 설정으로 관리하고 실제 배포 환경과 맞춥니다.
- `application.yaml`의 `app.integration.etl.kafka` 항목은 ETL의 현재 topic 이름을 반영한 연동 설정 초안입니다. bootstrap 주소 기본값은 로컬 `localhost:9092`, topic 기본값은 ETL 코드와 동일하며, Spring 응답 consumer group의 `review-data-backend` 기본값은 ETL consumer와 분리하기 위한 제안입니다. 결과 bucket은 ETL과 같은 `S3_BUCKET_NAME` 환경변수에서 읽도록 자리만 마련했습니다. 이 프로젝트에 Kafka/S3 연동 코드와 설정 바인딩이 아직 없어 현재는 문서화된 설정값이며 실제 동작에는 사용되지 않습니다.
- 설정을 추가할 때는 이름, 목적, 필수 여부, 기본값, 민감도 및 사용하는 컴포넌트를 문서화합니다.
- 필수 설정이 누락되거나 잘못된 경우 조기에 확인할 수 있도록 검증합니다. 민감한 값 자체를 오류 메시지나 로그에 기록하지 않습니다.
- 환경별 프로파일과 비밀 관리 방식은 실제 배포 구조와 운영 요구사항을 확인한 뒤 결정합니다.
- 환경변수, secret manager 등 구체적인 비밀 관리 수단을 미리 확정하지 않습니다.



## 9. 로깅

### 기본 컨벤션

- 로그는 운영상 필요한 상태와 오류 원인을 파악할 수 있도록 작성합니다.
- 비밀번호, API token, 인증 헤더 및 불필요한 개인정보를 로그에 남기지 않습니다.
- 예외가 여러 계층에서 중복 기록되어 로그가 과도하게 반복되지 않도록 합니다.
- 외부 API, DB, Kafka 등의 연동 상태를 진단할 수 있도록 필요한 식별 정보와 처리 결과를 남깁니다.
- 로깅 프레임워크, 구조화 로그 형식, 요청 추적 ID, 로그 수준 및 보존 정책은 운영 요구사항을 확인한 뒤 결정합니다.



## 10. 파일과 외부 저장소

ETL 프로젝트의 저장소 (https://github.com/JoHyungJun/review_data_etl_pipeline) 에서 관찰한 GitHub 작업 관행을 §14에 정리합니다.

### 기본 컨벤션

- 외부 파일이나 저장소를 사용할 때는 누가 생성하고 읽으며, 언제 삭제하는지 명확히 합니다.
- 파일 경로가 전달되었다는 사실만으로 다른 프로세스나 컨테이너에서 해당 파일을 읽을 수 있다고 가정하지 않습니다.
- 실행 디렉터리에 암묵적으로 의존하는 상대 경로 사용을 피합니다. 경로의 기준과 호스트·컨테이너 간 공유 방식을 명시합니다.
- 파일 크기, 보존 기간, 정리 시점, 접근 권한 및 민감 데이터 포함 여부를 검토합니다.
- 외부 시스템 호출에는 적절한 timeout 과 오류 처리가 필요합니다.
- 재시도를 도입할 때는 중복 요청, 중복 저장 및 부작용 가능성을 검토합니다.
- 외부 시스템이나 클라우드 리소스를 생성·변경하거나 비용을 발생시키는 작업은 `AGENTS.md` 의 승인 규칙을 따릅니다.
- 브랜치 생성, 이슈 발행, 커밋/PR 연결 규칙은 §14를 따릅니다.



## 11. 데이터베이스 및 외부 인프라/기술 스택/라이브러리

### 아키텍처

- backend 는 애플리케이션 데이터의 영속성과 관리를 담당합니다.
- ETL은 리뷰 수집·가공 후 S3에 결과를 저장하며, Kafka 요청을 소비하고 결과를 Kafka에 발행하는 방향입니다.
- Spring은 Kafka로 ETL 요청·결과를 주고받고, 승인된 S3 객체 위치에서 결과를 읽어 PostgreSQL에 저장하는 목표 흐름입니다.
- ETL의 FastAPI 코드는 저장소에 남아 있지만 Spring 연동의 현재 기본 경로로 사용하지 않습니다.

### 기본 원칙

- 데이터 모델, 트랜잭션 경계, 이벤트 스키마 및 이벤트 발행 방식은 데이터 일관성에 영향을 주므로 개발자 승인 없이 임의로 확정하지 않습니다.
- 재시도와 중복 이벤트를 어떻게 처리할지 설계합니다.
- 이벤트 소비자는 중복 이벤트 또는 재처리 가능성을 고려합니다.
- 멱등성, 재시도, DLQ 및 outbox 적용 여부는 요구사항과 대안을 비교한 뒤 결정합니다.
- 이벤트 계약에는 이벤트 목적, 스키마, 식별자, 호환성 및 발행 시점을 명확히 합니다.
- Kafka와 S3는 ETL 연동 방향으로 결정되었지만 Spring 의존성, AWS 인증, bucket/key 전달 방식 및 소비 신뢰성 설정은 구현 전에 구체화합니다. PostgreSQL 및 향후 RAG/vector 관련 구성은 승인된 설계에 따라 도입합니다.



## 12. 주석과 문서화

### 기본 컨벤션

- 주석은 코드만으로 알기 어려운 이유, 제약, 의도 또는 외부 계약을 설명합니다.
- 코드가 수행하는 동작을 그대로 반복하는 주석은 피합니다.
- 공개 API 계약, 비자명한 업무 규칙, 중요한 제약 및 운영에 필요한 설정은 필요한 문서 또는 Javadoc 으로 설명합니다.
- 모든 클래스와 메서드에 형식적인 Javadoc 을 기계적으로 강제하지 않습니다.
- TODO 주석은 가능하면 필요한 이유와 해결 조건을 명확히 작성합니다.
- API 계약, DB 스키마, 환경변수, 빌드·테스트·배포 절차를 변경하면 관련 문서를 구현과 일치하도록 갱신합니다.
- 문서에 확정된 사실과 미결정 사항을 구분하고, 계획을 이미 구현된 기능처럼 기술하지 않습니다.



## 13. 문서 유지보수

- 이 문서는 실제 구현과 개발자가 승인한 결정에 맞춰 갱신합니다.
- 구현이 문서와 다르면 문서가 오래된 것인지, 구현이 의도와 다른 것인지 개발자에게 확인합니다.
- 문서와 코드를 임의로 한쪽에 맞추지 말고 필요한 경우 개발자에게 확인합니다.
- 단순한 구현 세부사항까지 모두 컨벤션으로 만들지 않습니다. 여러 기능에 반복 적용되거나 향후 변경 비용을 줄이는 규칙을 우선 문서화합니다.



## 14. GitHub 작업 컨벤션

### 확인된 ETL 저장소 관행

아래는 `review_data_etl_pipeline` 저장소의 `develop` 브랜치와 Issue/PR 사례에서 반복 확인한 형식입니다. ETL 저장소의 Python 구현 규칙을 Spring 코드 규칙으로 가져오는 것은 아닙니다.

- 브랜치는 `유형/영역/세부사항` 형태를 사용합니다. 예: `feat/infrastructure/aws-docker`, `test/infrastructure/deploy-application`.
- 커밋 제목은 `feat: ...`, `fix: ...`, `refactor: ...`, `chore: ...`, `test: ...` 등 Conventional Commits 접두어를 사용하고, 관련 번호를 `(#14)`처럼 붙인 사례가 있습니다.
- Issue 및 PR 제목은 `[feat] ...`, `[test] ...`처럼 대괄호 유형 표기를 사용합니다.
- Issue 본문은 `Purpose`, `Tasks`, `Notes` 섹션을 반복 사용합니다. `Test`, `Related Issue`는 작업에 따라 추가되었습니다.
- PR 본문도 `Purpose`, `Tasks`, `Notes`를 사용하고, `Test`, `Related Issue`를 포함한 사례가 있습니다. 관련 Issue는 `Related Issue` 섹션에 `#번호`로 적었으며, 자동 종료 키워드 사용은 확인되지 않았습니다.
- ETL PR은 `develop`을 대상으로 병합됐습니다. ETL 저장소에는 사용자 지정 Issue/PR 템플릿이 확인되지 않았습니다.

### 브랜치 이름

- 브랜치 형식은 `유형/영역/세부사항`으로 통일합니다. 이는 `AGENTS.md`의 기존 `[기능 종류]/[작업 종류]/[세부 사항]` 원칙을 실제 ETL 사례에 맞춰 구체화한 것입니다.
- 유형은 작업에 맞게 `feat`, `fix`, `refactor`, `chore`, `docs`, `test` 중에서 선택합니다.
- 영역은 기능 또는 변경 대상을 짧게 나타내고, 세부사항은 브랜치 목적을 구체적으로 설명합니다. 각 요소는 소문자 kebab-case를 사용합니다.
- 예시:
  - `feat/review/collect-api`
  - `fix/etl/timeout-handling`
  - `docs/github/conventions`

### 커밋 메시지

- 제목은 `type: 변경 내용을 간결하게 설명 (#이슈번호)` 형식을 사용합니다.
- ETL 저장소의 표기와 맞춰 제목은 대괄호가 아닌 Conventional Commits 접두어를 사용합니다. 제목 설명은 기존 커밋 사례처럼 한국어로 작성할 수 있습니다.
- 유형은 브랜치 유형과 같은 어휘를 사용합니다. scope를 추가하는 형식, 본문/footers, breaking change 표기는 필요 사례가 생기면 별도 합의합니다.
- 예시: `feat: ETL 수집 요청 DTO 추가 (#12)`
- 커밋은 하나의 검토 가능한 변경을 설명하며, 이슈 번호는 해당 작업의 Issue를 가리킵니다.

### Issue 제목 및 본문

- 모든 작업은 구현이나 문서 변경 전에 GitHub Issue로 등록합니다.
- 제목은 `[유형] 작업 요약` 형식으로 작성합니다. ETL 저장소의 기존 제목 표기를 유지합니다.
- 예시: `[feat] ETL 수집 요청 DTO 추가`
- 본문 템플릿:

```markdown
## Purpose
해결하려는 문제와 작업 목적

## Tasks
- [ ] 검토 가능한 완료 조건
- [ ] 필요한 테스트 또는 문서화

## Notes
제약, 설계 선택, 의존 관계 및 미결 사항
```

- `Test`가 목적/완료 조건과 별도로 필요한 경우 `## Test` 섹션을 추가하고 검증 방법을 적습니다. 관련 Issue는 `## Related Issue`에 `#번호`로 적습니다.
- 라벨 사용 여부와 라벨 사전은 Spring 저장소에서 아직 정해지지 않았습니다. ETL 라벨 `feature`와 제목 유형 `feat`는 표기가 달랐으므로 그대로 복제하지 말고 저장소 라벨을 별도 검토합니다.

### Pull Request 제목 및 본문

- 모든 작업 결과는 PR로 제출해 검토합니다. 승인된 코드의 PR 대상 브랜치는 `develop`입니다.
- 제목은 Issue와 같은 `[유형] 작업 요약` 형식을 사용합니다.
- 예시: `[feat] ETL 수집 요청 DTO 추가`
- 본문 템플릿:

```markdown
## Purpose
변경 목적

## Tasks
- [x] 완료한 작업과 Issue 완료 조건

## Notes
주요 결정, 영향 범위, 미결 사항 또는 후속 작업

## Test
실행한 검증과 결과 (실행하지 않은 항목은 사유 기재)

## Related Issue
#<이슈번호>
```

- Issue를 자동 종료하는 `Closes #번호` 등의 키워드는 사용하지 않습니다. ETL 사례처럼 `Related Issue`에 번호를 연결합니다.
- PR 검토 및 병합은 `AGENTS.md`의 승인 절차를 따릅니다. PR 생성/검토만으로 병합 승인을 간주하지 않습니다.

### Issue·브랜치·커밋·PR 연결 및 작업 절차

1. 모든 작업에 GitHub Issue를 만들고 목적, 완료 조건, 검증 방법, 미결 설계를 기록합니다.
2. Issue 번호를 기준으로 브랜치를 만들고, 커밋 제목에 `(#번호)`로 연결합니다.
3. 작업 변경을 검토하고 필요한 테스트를 실행한 뒤, Issue의 완료 조건과 결과를 PR 본문에 반영합니다.
4. PR 본문의 `Related Issue`에 `#번호`를 적습니다. 이 연결은 추적 목적이며 Issue를 자동 종료하지 않습니다.
5. 아키텍처, API 계약, 데이터 모델, 의존성, 보안, 데이터 일관성 또는 외부 시스템 선택이 필요하면 구현 전에 대안과 영향을 설명하고 개발자 승인을 받습니다. 작은 변경은 `AGENTS.md`의 간소화된 절차를 따릅니다.
6. 커밋, Push 및 병합은 개발자의 명시적인 승인 후에만 수행합니다. 비밀정보와 불필요한 생성물을 포함하지 않았는지 확인하고, 커밋 전 스테이징 내용을 검토합니다.
7. PR 대상은 `develop`으로 합니다. 초기 기준 커밋 `2df038b`을 `main`과 `develop`에 Push해 원격 통합 브랜치를 마련했습니다. `develop`은 개발 PR의 기준 브랜치입니다. `main`의 릴리스/배포 역할은 아직 별도로 정하지 않았습니다.

### 작업 단위별 브랜치 순환 절차

각 작업 단위는 순차적으로 진행합니다. 이전 작업의 PR이 `develop`에 병합되고 로컬 `develop`을 최신화한 뒤 다음 작업 브랜치를 시작합니다.

1. 작업을 시작하기 전에 현재 브랜치와 작업 트리 상태를 확인합니다. 작업 트리에 변경이 남아 있으면 이를 보존하고, 임의로 삭제하거나 stash/reset하지 않습니다.
2. 직전 작업의 PR이 개발자 검토 및 승인 후 `develop`에 병합된 것을 확인합니다.
3. 로컬 `develop`으로 이동하고 원격 변경을 fast-forward로 반영합니다.

   ```bash
   git switch develop
   git pull --ff-only origin develop
   ```

4. 최신화된 `develop`에서 다음 작업 단위의 Issue 전용 브랜치를 새로 만듭니다. 브랜치 이름은 위의 `유형/영역/세부사항` 형식을 따릅니다.

   ```bash
   git switch -c feat/review/collect-api
   ```

5. 해당 브랜치에서 Issue 범위만 구현하고 검증합니다. 작업이 끝나면 브랜치를 Push하고 `develop` 대상 PR을 만듭니다.
6. PR이 병합되기 전에는 다음 작업 단위의 브랜치를 만들지 않습니다. PR 병합 후 3단계부터 반복합니다.

`develop`이나 `main`에서 직접 기능 작업을 하지 않습니다. 브랜치를 바꾸기 전 작업 트리가 깨끗한지 확인하며, 사용자 변경이 남아 있으면 안전하게 보존하는 방법을 먼저 정합니다.

### Kafka request/response 및 ETL 연동

- ETL Kafka 현재 계약의 기준은 §5에 기록한 `develop` 커밋이며, 작업 시작 시 최신 코드에서 topic, DTO, 설정과 S3 산출 형식을 다시 확인합니다.
- Spring 요청 producer는 `pipeline-request`에 `job_id`와 `payload`를 포함한 UTF-8 JSON을 발행하고, 결과 consumer는 `pipeline-response`에서 `job_id`, 처리 status, payload를 읽는 방향입니다.
- ETL 코드의 현재 `final_output_path`는 S3 bucket을 포함하지 않는 경로 문자열입니다. Spring 환경변수 bucket과 결합할지, ETL이 full `s3://bucket/key` URI를 발행하도록 변경할지는 별도 계약 결정을 기록합니다.
- S3 접근 권한, 객체 보존/정리, Parquet schema, 메시지 상관관계·중복·재처리 정책은 실제 계약을 확인하고 확정합니다.
- Spring 사용자 REST API의 요청/응답과 오류 계약은 ETL Kafka payload와 별도로 정의합니다.
