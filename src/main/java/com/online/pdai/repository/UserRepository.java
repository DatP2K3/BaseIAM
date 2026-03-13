package com.online.pdai.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.online.pdai.entity.User;
import com.online.pdai.repository.extend.UserRepositoryExtend;
import com.online.pdai.support.enums.EntityStatus;

public interface UserRepository extends JpaRepository<User, UUID>, UserRepositoryExtend {
    Optional<User> findByUserNameAndStatus(String username, EntityStatus status);

    Optional<User> findByEmailAndStatus(String email, EntityStatus status);

    List<User> findAllByIdInAndStatus(List<UUID> userIds, EntityStatus status);

    Optional<User> findByIdAndStatus(UUID userId, EntityStatus status);

    @Query("SELECT DATE_TRUNC(:bucket, u.createdAt) as bucket, COUNT(u) as cnt "
            + "FROM User u WHERE u.status = :status "
            + "AND (:fromDate IS NULL OR u.createdAt >= :fromDate) "
            + "AND (:toDate IS NULL OR u.createdAt <= :toDate) "
            + "GROUP BY DATE_TRUNC(:bucket, u.createdAt) "
            + "ORDER BY bucket")
    List<Object[]> aggregateByBucket(
            @Param("bucket") String bucket,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate,
            @Param("status") com.online.pdai.support.enums.EntityStatus status);
}
