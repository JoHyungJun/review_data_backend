# 로컬 PostgreSQL 개발 환경

## 사전 조건

- Windows에서는 Docker Desktop이 실행 중이어야 합니다.
- 이 구성은 로컬 개발용 PostgreSQL 18 컨테이너입니다. 포트는 `127.0.0.1:5432`에서만 접근할 수 있습니다.
- DB 스키마는 애플리케이션 시작 시 Flyway가 migration으로 생성하고, Hibernate는 `validate`로 검사합니다.

## 최초 설정

저장소 루트에서 예시 환경 파일을 복사한 뒤 `DB_PASSWORD`를 로컬에서 사용할 임의의 비밀번호로 바꿉니다.

```powershell
Copy-Item local-postgres.env.example local-postgres.env
```

`local-postgres.env`는 비밀값을 담는 로컬 파일이며 Git에 추가하지 않습니다.

## PostgreSQL 실행 및 Spring 연결

같은 PowerShell 세션에서 다음을 실행합니다. 환경변수를 현재 세션에 불러오면 Compose와 Spring이 같은 DB 접속 정보를 사용합니다.

```powershell
Get-Content local-postgres.env | ForEach-Object {
    if ($_ -match '^\s*([^#=]+)=(.*)$') {
        Set-Item -Path "Env:$($matches[1])" -Value $matches[2]
    }
}

docker compose --env-file local-postgres.env up -d --wait postgres
.\gradlew.bat bootRun
```

애플리케이션 시작 로그에서 Flyway migration 적용과 Spring Boot 시작을 확인합니다. 회원가입 endpoint를 호출해 PostgreSQL 저장까지 확인할 수 있습니다.

## 중지 및 데이터 초기화

컨테이너만 중지하고 DB 데이터를 유지하려면:

```powershell
docker compose --env-file local-postgres.env down
```

로컬 DB 데이터를 모두 지우고 처음부터 만들 때만 named volume을 삭제합니다. 이 명령은 해당 로컬 DB의 데이터를 영구 삭제합니다.

```powershell
docker compose --env-file local-postgres.env down --volumes
```

## 접속 설정

Spring 설정은 기존 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` 환경변수를 사용합니다. 기본 JDBC URL은 `jdbc:postgresql://localhost:5432/review_data`입니다. PostgreSQL 드라이버와 Flyway PostgreSQL 모듈은 이미 Gradle에 등록되어 있습니다.
