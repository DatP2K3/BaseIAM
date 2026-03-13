# PROJECT CONTEXT - PDAI Backend

Tai lieu nay la "ngu canh lam viec" de bat ky lan trien khai tiep theo (nguoi hoac AI) co the bam sat cau truc va quy tac cua project.

## 1) Tong quan nhanh

- **Loai project**: Spring Boot backend (Maven, Java 17)
- **Artifact**: `com.online:pdai:0.0.1-SNAPSHOT`
- **Main class**: `src/main/java/com/online/pdai/PDAIApplication.java`
- **Port mac dinh**: `8888`
- **Database**: PostgreSQL + Liquibase (`ddl-auto: validate`)
- **Auth**: JWT RSA (`keystore.jks`) + Spring Security Resource Server
- **Cache**: Redis (OTP quen mat khau, token cache)
- **Email**: Spring Mail + Thymeleaf template
- **API docs**: SpringDoc OpenAPI (`/swagger-ui.html`)

## 2) Cau truc thu muc va vai tro

### Core source

- `src/main/java/com/online/pdai/controller`: REST API endpoint layer (`UserController`, `RoleController`)
- `src/main/java/com/online/pdai/service`: Service interface
- `src/main/java/com/online/pdai/service/impl`: Business logic implementation
- `src/main/java/com/online/pdai/repository`: JPA repository + custom query extension
- `src/main/java/com/online/pdai/entity`: JPA entities (users, roles, permissions, request_logs, ...)
- `src/main/java/com/online/pdai/dto/request`: Request DTO + validation
- `src/main/java/com/online/pdai/dto/response`: Response DTO + wrapper `Response<T>`
- `src/main/java/com/online/pdai/mapper`: MapStruct mapper (`RequestMapper`, `UserMapper`, `RoleMapper`)
- `src/main/java/com/online/pdai/config`: Security, JWT, Redis, i18n, OpenAPI, audit
- `src/main/java/com/online/pdai/exception`: `PDAIException`, `PDAIError`, `GlobalExceptionHandler`
- `src/main/java/com/online/pdai/aop`: Request logging aspect (`InboundRequestAspect`)
- `src/main/java/com/online/pdai/schechudle`: Scheduled cleanup job for request logs
- `src/main/java/com/online/pdai/support`: utils, enums, converters

### Resources

- `src/main/resources/application.yaml`: app config
- `src/main/resources/db/changelog`: Liquibase changelog
- `src/main/resources/i18n`: message bundles (`messages.properties`, `messages_vi.properties`)
- `src/main/resources/templates`: email templates (`email-otp.html`, `email-welcome.html`, ...)

### Test

- Bỏ qua

## 3) Luong xu ly chuan (pattern can bam theo)

### Pattern API

1. Controller nhan request DTO
2. Validate (`@Valid`) o boundary layer
3. Gọi service interface
4. Service xu ly business rule + repository
5. Throw `PDAIException(PDAIError.XXX)` khi loi nghiep vu
6. Tra ve `Response.of(data)` hoac `Response.ok()`

### Pattern du lieu

- Entity status duoc quan ly bang enum `EntityStatus` (`ACTIVE`, `INACTIVE`)
- Truy van thuong co dieu kien theo status
- Chuyen doi Request/Entity/DTO bang MapStruct
- Search nang cao dung custom repository impl (JPA dynamic query)

### Pattern bao mat

- Public endpoints duoc khai bao trong `HttpSecurityConfiguration.PUBLIC_ENDPOINTS`
- Password encode bang `BCryptPasswordEncoder`
- JWT sign/verify bang RSA key pair (`TokenProvider`, `JwtProperties`)
- Co co che invalid token thong qua `TokenCacheService`

### Pattern OTP quen mat khau

- Tao OTP 6 so bang `SecureRandom`
- Luu Redis key prefix: `password_reset_otp:{email}`
- TTL mac dinh: 5 phut
- Verify OTP -> update password -> xoa OTP -> gui email xac nhan

## 4) Quy tac coding suy ra tu code hien tai

- **Kien truc layer ro rang**: `controller -> service -> repository`
- **Exception theo ma loi**: dung enum `PDAIError`, khong throw string tuy y
- **I18n**: message key trong enum loi, resolve message tai global handler
- **Response contract**: uu tien wrapper `Response<T>` cho API thanh cong
- **Migration-first schema**: thay doi DB qua Liquibase changelog, khong rely vao Hibernate auto create/update
- **Dinh dang code**: Spotless + palantir-java-format trong Maven phase compile
- **Lombok convention**: `@RequiredArgsConstructor`, `@Slf4j`, `@Data`, builder

## 5) Skill can co de lam viec hieu qua voi project

### Bat buoc

- Java 17
- Spring Boot 3.x
- Spring Web, Validation, Data JPA
- Spring Security + OAuth2 Resource Server (JWT)
- PostgreSQL + SQL schema design
- Liquibase changelog management
- Redis basics (TTL, key design)
- Maven lifecycle

### Nen co

- MapStruct
- Thymeleaf email template
- Swagger/OpenAPI
- AOP (request logging)
- Scheduling/cron trong Spring
- i18n va message source

## 6) Quy tac trien khai feature moi (playbook)

1. Xac dinh API contract: request/response DTO + error codes
2. Them/doi DB schema qua file changelog moi trong `db/changelog/changes`
3. Cap nhat entity/repository/mapstruct
4. Implement service interface + impl theo business flow
5. Cap nhat controller endpoint + annotation OpenAPI
6. Them message key vao `messages.properties` va `messages_vi.properties`
7. Neu co email: them template Thymeleaf trong `resources/templates`
8. Neu can public endpoint: cap nhat `PUBLIC_ENDPOINTS` trong security config
9. Chay format/build truoc khi merge

## 7) Checklist review truoc khi dong task

- [ ] Khong sua file generated hoac thu muc `target/`
- [ ] Khong bo qua `EntityStatus` filter neu domain can trang thai
- [ ] Da map loi nghiep vu vao `PDAIError`
- [ ] Da them i18n key cho thong diep moi
- [ ] Da cap nhat Liquibase neu co doi schema
- [ ] Da xac nhan endpoint co security dung muc
- [ ] Da format code theo Spotless
- [ ] Da chay build toi thieu


## 8) Files neo de doc nhanh truoc moi task

- `pom.xml`
- `src/main/resources/application.yaml`
- `src/main/java/com/online/pdai/config/HttpSecurityConfiguration.java`
- `src/main/java/com/online/pdai/exception/PDAIError.java`
- `src/main/java/com/online/pdai/exception/GlobalExceptionHandler.java`
- `src/main/java/com/online/pdai/controller/UserController.java`
- `src/main/java/com/online/pdai/service/impl/UserServiceImpl.java`
- `src/main/resources/db/changelog/db.changelog-master.xml`

---

Cap nhat lan cuoi: 2026-03-13

