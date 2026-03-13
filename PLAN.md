Bài toán của nền tảng **PDAI** (Auto Farming giả lập Cookie cho Video/Image AI). Đây là một hệ thống phân tán yêu cầu tính toàn vẹn dữ liệu cao, xử lý message queue với khối lượng lớn, và đặc biệt là cơ chế failover (chuyển đổi cookie) mượt mà cho Worker.

Dưới đây là **Bản thiết kế kiến trúc và Kế hoạch triển khai chi tiết**, được chuẩn hóa theo mô hình Microservices/Modular Monolith với hệ sinh thái Java Spring Boot.

---

### 1. LỘ TRÌNH TRIỂN KHAI (6 TUẦN)

**Tuần 1: Foundation & Infrastructure (Thiết lập Nền tảng)**
Tận dụng phần IAM tôi đã triển khai sẵn, sửa đổi hoặc xoá bỏ nếu cần thiết

- Thiết lập repository (Git), CI/CD pipelines.
- Cấu hình Kafka (với 3 topics: `video-jobs`, `vton-jobs`, `model-gen-jobs`), và Redis (đã có, cấu hình thêm để dùng cho caching/rate-limiting nếu cần).
- Cấu hình Spring Security với JWT (phân quyền User/Admin/Worker).

**Tuần 2: Database Schema, Security & Assets**

- Triển khai Liquibase để quản lý DB Migration.
- Lưu trữ Cookie, tích hợp thuật toán **AES-256** (chỉ mã hóa/giải mã ở tầng Service, DB chỉ lưu chuỗi cipher). Triển khai Assets (Metadata thư viện hình ảnh, VTON).

**Tuần 3: Core Orchestrator & Job Engine**

- Thuật toán **Spintax Parser**: Trích xuất chuỗi `{A|B}` và tính toán tổ hợp để sinh ra bulk jobs.
- Logic chia nhỏ Job (Job Splitting): Từ 1 Project tạo ra N Jobs con.
- Tích hợp Kafka Producer: Đẩy Jobs vào các topic tương ứng.

**Tuần 4: Worker API & Auto-Switch Cookie Logic**

- API cho Electron App: Nhận job, report progress.
- Xây dựng luồng **Failover (Auto-Switch Cookie)**: Tiếp nhận tín hiệu `Cookie Die` từ Worker -> Khóa account hiện tại ở DB -> Cấp Cookie dự phòng trạng thái `Ready` trong tích tắc bằng Transaction.
- Tích hợp WebSocket (STOMP) để push trạng thái realtime về UI (Web Dashboard).

**Tuần 5: Billing, Webhook & Affiliate**

- Quản lý Credit: Trừ credit atomatically khi Job Success (hoặc pending credit khi đang chạy).
- Xây dựng hệ thống Webhooks (Event-driven) để bắn notification qua Telegram/Discord dựa trên sự thay đổi trạng thái Job.
- Logic Affiliate: Ref-code, tính toán % hoa hồng cộng vào ví/credit.

**Tuần 6: Optimization & Load Testing**

- Tối ưu HikariCP (Connection Pool) và Kafka Consumer.
- Chạy tải (JMeter/Gatling) giả lập 2000-5000 Electron Workers kết nối đồng thời.
- Cấu hình Monitoring (Prometheus + Grafana) & Centralized Logging (ELK/Loki).

---

### 2. PHÁC THẢO CẤU TRÚC DATABASE (ERD)

Sơ đồ dưới đây tập trung vào các domain cốt lõi. Sử dụng PostgreSQL để đảm bảo tính ACID do dính dáng tới Credit của User.

```mermaid
erDiagram
    USERS ||--o{ PROJECTS : manages
    USERS ||--o{ ACCOUNTS : owns
    USERS ||--o{ ASSETS : stores
    USERS ||--o{ AFFILIATE_HISTORY : earns

    PROJECTS ||--o{ JOBS : contains

    ACCOUNTS ||--o{ JOBS : executes_with

    USERS - đã có, bổ sung thêm field nếu cần

    ACCOUNTS {
        UUID id PK
        UUID user_id FK
        Enum platform "VIDEO_AI, IMAGE_AI"
        String encrypted_cookie "AES-256 Encrypted"
        Enum status "READY, RUNNING, DEAD, BLOCKED"
        DateTime last_used_at
    }

    PROJECTS {
        UUID id PK
        UUID user_id FK
        String name
        Text spintax_config
        Integer total_jobs
        Enum status "PENDING, PROCESSING, COMPLETED"
    }

    JOBS {
        UUID id PK
        UUID project_id FK
        UUID account_id FK
        Enum job_type "VTON, MODEL_GEN, VIDEO"
        Jsonb payload "Chứa prompt, params đã giải mã spintax"
        Enum status "PENDING, PULLED, RUNNING, SUCCESS, FAILED"
        Text error_log
        DateTime updated_at
    }

    ASSETS {
        UUID id PK
        UUID user_id FK
        Enum type "IMAGE, VIDEO, AUDIO"
        String file_url "S3/R2 URL"
        Jsonb metadata
        DateTime uploaded_at
    }
```

---

### 3. SEQUENCE DIAGRAM: LUỒNG TẠO VTON HÀNG LOẠT VÀ AUTO-SWITCH COOKIE

Luồng này thể hiện vai trò "Bộ não điều phối" của Backend, hoàn toàn không gọi trực tiếp AI, chỉ làm việc với Client Dashboard (Tạo Job) và Electron Worker (Chạy Job).

```mermaid
sequenceDiagram
    participant U as User (Dashboard)
    participant BE as Spring Boot (BE)
    participant K as Apache Kafka
    participant W as Electron Worker
    participant DB as PostgreSQL

    U->>BE: 1. POST /api/projects (Spintax Prompt, Bulk VTON)
    activate BE
    BE->>BE: 2. Parse Spintax -> Sinh 100 VTON Jobs
    BE->>DB: 3. Lưu Project & 100 Jobs (Status: PENDING)
    BE->>K: 4. Produce 100 events vào Topic `vton-jobs`
    BE-->>U: 5. Code 200 OK (Project ID)
    deactivate BE

    W->>K: 6. Consume message từ `vton-jobs`
    activate W
    W->>BE: 7. GET /api/worker/cookie (Lấy Cookie để chạy)
    BE->>DB: 8. Lấy 1 Account "READY" & Giải mã AES-256
    BE-->>W: 9. Trả về Cookie rõ (Plain text trong response RAM)

    Note over W: Worker dùng Cookie call API AI platform<br/>(Bị từ chối do Cookie hết hạn/bị chặn)
    W-->>BE: 10. POST /api/worker/error (Cookie Die)

    activate BE
    BE->>DB: 11. Đánh dấu Cookie status = DEAD
    BE->>DB: 12. Transaction: Tìm Cookie mới state READY
    BE-->>W: 13. Cấp Cookie mới
    deactivate BE

    Option Nhận Cookie Mới Thành Công:
        Note over W: Worker call lại AI Platform thành công
        W->>BE: 14. POST /api/worker/job/success (Kèm Asset URL)
        BE->>DB: 15. Cập nhật Job SUCCESS, trừ Credit
        BE->>DB: 16. Lưu Metadata vào ASSETS
        BE->>U: 17. STOMP WebSocket push "% Tiến độ"
    deactivate W
```

---

### 4. BÀI TOÁN TỐI ƯU CHỊU TẢI (MÀNG LƯỚI THOUSANDS OF WORKERS)

Vì là nền tảng Auto Farming, khi scale lên hàng ngàn máy khách (Workers) đồng loạt kéo Job và báo cáo, Backend dễ bị nghẽn ở hai điểm: **Database Connections** và **Kafka Consumption**.

#### A. Tối ưu Connection Pool (HikariCP)

Không thể cài đặt pool size quá dài dẫn tới Out Of Memory, cũng không quá thấp gây ra Timeout.

- **Quy tắc tính Maximum Pool Size:** `(Số CPU Cores * 2) + Số lượng Disk Spindles (thường là 1 cho SSD)` cho mỗi Instance BE. Ví dụ BE 4 core thì pool size ~ 10-15 là cực kỳ tối ưu. Scale hệ thống bằng cách tăng số lượng Spring Boot Pods lên (Horizontal Pod Autoscaling) thay vì tăng rập khuôn maxPoolSize.
- **Cấu hình Spring Boot (`application.yml`):**
  ```yaml
  spring:
    datasource:
      hikari:
        maximum-pool-size: 15 # Giới hạn giữ cho DB không kham quá nhiều query song song (gây lock)
        minimum-idle: 5
        connection-timeout: 3000 # Fail-fast: Cắt gánh nặng request sau 3s nếu DB đang nghẽn
        idle-timeout: 600000
        max-lifetime: 1800000 # Khởi tạo lại kết nối cũ, tránh memory leak ở layer TCP
  ```
- **Áp dụng `@Transactional` có chọn lọc:** Chỉ mở transaction ở các block code thực sự cần (ví dụ: cấp phát Cookie, trừ tiền). Những query đọc-ghi log bình thường không dùng transaction để nhả connection về Pool nhanh nhất.

#### B. Tối ưu Kafka Consumer Groups cho hệ thống phân tán

Luôn tuân thủ quy tắc số Worker Pods (Spring Boot instances) $\leq$ Số Partitions của Topic.

- **Tăng Kafka Partitions:** Nếu có 3 topics (`vton`, `model-gen`, `video`), hãy chia mỗi topic thành **ít nhất 6 - 12 partitions**. Điều này cho phép scale Spring Boot instances lên 6 - 12 nodes đọc song song mà không dẫm chân lên nhau.
- **Consumer Tuning (Dành cho Spring `@KafkaListener`):**
  ```yaml
  spring:
    kafka:
      consumer:
        group-id: pdai-job-processor-group
        enable-auto-commit: false # Quản lý commit bằng tay để kiểm soát toàn vẹn Job
        max-poll-records: 50 # Thay vì kéo 500 records/lần, kéo ít một để xử lý nhanh và tránh rebalance
        properties:
          session.timeout.ms: 45000
          heartbeat.interval.ms: 15000
      listener:
        concurrency: 3 # Tạo 3 luồng trong 1 App lắng nghe 3 partitions (Tối ưu CPU local)
        ack-mode: MANUAL_IMMEDIATE # Xác nhận (ack) ngay khi update DB thành công
  ```
- **Xử lý Backpressure cho Webhooks & Socket:** Bắn notification/socket là I/O task chậm. Hãy tách việc đẩy Message ra một `ThreadPoolTaskExecutor` (Asynchronous Async) để giải phóng luồng Kafka worker về tiếp tục kéo Job mới.

#### C. Xử lý "Bão Update" DB (Database Write-Storm)

Hàng nghìn máy cập nhật trạng thái `RUNNING -> SUCCESS` sẽ gây quá tải khối Write của Postgres.

- **Giải pháp:** Sử dụng **Redis/Memcached** làm buffer.
- Khi worker báo cáo `% tiến độ`, chỉ update vào Redis. Sẽ có một cronjob chạy mỗi 5 giây (hoặc dùng `@Scheduled`) gom batch lại và bắn khối lệnh `UPDATE JOBS...` (Batch Update) vào PostgreSQL.
