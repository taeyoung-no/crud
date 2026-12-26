# CRUD

학습용 게시판 프로젝트입니다. [링크](https://crud.taeyoung-no.com)

## 목차
1. [개발 노트](#개발-노트)
2. [기술 스택](#기술-스택)
3. [로컬 실행](#로컬-실행)

## 개발 노트
[N+1](https://taeyoung-no.github.io/2026/12/13/crud-n+1.html)
- 게시글 목록 한 페이지(20개) 조회에 쿼리가 43번 실행되는 N+1 문제를 Join Fetch와 Batch Fetch, `GROUP BY`로 해결, 4번으로 감소
- 작성자 Join Fetch로 hash join과 filesort가 발생해 첫 페이지 지연이 약 0.4s에서 약 1s로 늘어나는 문제를 Batch Fetch로 해결, 150.1ms로 감소

[좋아요 기능 동시성 문제와 인덱스 설계](https://taeyoung-no.github.io/2026/12/13/crud-like.html)
- 인기순 정렬 비용을 줄이기 위해 좋아요 개수를 게시글 테이블에 반정규화
- 동시에 좋아요를 누르면 같은 값을 읽고 1을 더해 개수가 덜 오르는 문제를 데이터베이스 원자적 증가로 해결
- 하루 동안 작성된 글 중 인기순 조회를 위해 인덱스를 좋아요가 아닌 작성 시각으로 변경

[인기글 조회 시 Cache Stampede 해결과 응답 지연 개선](https://taeyoung-no.github.io/2026/12/13/crud-cache.html)
- 인기글 조회가 100RPS를 처리하지 못하는 문제를 Redis Cache-Aside로 해결, p95 1.07s
- 캐시가 만료될 때 요청이 몰려 30초간 데이터베이스를 399번 조회하는 Cache Stampede를 singleflight로 해결, 26번으로 감소, p95 151.12ms
- 캐시를 갱신하는 동안 모든 요청이 대기하는 문제를 stale-while-revalidate로 해결, p95 5.21ms

## 기술 스택
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?logo=typescript&logoColor=white)
![React](https://img.shields.io/badge/React-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-646CFF?logo=vite&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-06B6D4?logo=tailwindcss&logoColor=white)

![Java](https://img.shields.io/badge/Java-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6DB33F?logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?logo=mysql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-FF4438?logo=redis&logoColor=white)
![k6](https://img.shields.io/badge/k6-7D64FF?logo=k6&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)
![Amazon S3](https://img.shields.io/badge/Amazon%20S3-569A31?logo=amazons3&logoColor=white)
![Amazon EC2](https://img.shields.io/badge/Amazon%20EC2-FF9900)
![Amazon RDS](https://img.shields.io/badge/Amazon%20RDS-527FFF)
![Amazon ElastiCache](https://img.shields.io/badge/Amazon%20ElastiCache-C925D1)
![Amazon CloudFront](https://img.shields.io/badge/Amazon%20CloudFront-8C4FFF)


## 로컬 실행
### 요구사항
- Java 21
- Node.js 22
- Docker, Docker Compose
- AWS 자격 증명 (`~/.aws/credentials`)
- k6 (부하 테스트 시)

### 인프라
```bash
cd backend
docker compose up -d
```

### 개발 서버
```bash
# 백엔드 (8080)
cd backend
./gradlew bootRun
```

```bash
# 프론트엔드 (5173)
cd frontend
npm install
npm run dev
```
