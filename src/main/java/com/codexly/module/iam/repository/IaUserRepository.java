package com.codexly.module.iam.repository;

import com.codexly.module.iam.entity.IaUserEntity;
import com.codexly.module.iam.record.UserWithRolesRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IaUserRepository extends JpaRepository<IaUserEntity, UUID> {

    boolean existsByUsername(String username);

    Optional<IaUserEntity> findByUsername(String username);

    Optional<IaUserEntity> findByStaffId(UUID staffId);

    @Query(value = """
            SELECT
                u.id           AS userId,
                u.username     AS username,
                u.password     AS password,
                u.status       AS status,
                s.id           AS staffId,
                s.first_name   AS firstName,
                s.last_name    AS lastName,
                s.email        AS email,
                r.id           AS roleId,
                r.name         AS roleName,
                p.id           AS permissionId,
                p.path         AS permissionPath,
                p.method       AS permissionMethod
            FROM ia_users u
            JOIN ia_staff s           ON s.id = u.staff_id
            LEFT JOIN ia_user_roles ur ON ur.user_id = u.id
            LEFT JOIN ia_roles r       ON r.id = ur.role_id AND r.is_active = true
            LEFT JOIN ia_permissions p ON p.role_id = r.id
            WHERE u.username = :username
              AND u.is_active = true
            """, nativeQuery = true)
    List<UserWithRolesRow> findDetailsByUsername(@Param("username") String username);

    @Query(value = """
            SELECT
                u.id           AS userId,
                u.username     AS username,
                u.password     AS password,
                u.status       AS status,
                s.id           AS staffId,
                s.first_name   AS firstName,
                s.last_name    AS lastName,
                s.email        AS email,
                r.id           AS roleId,
                r.name         AS roleName,
                p.id           AS permissionId,
                p.path         AS permissionPath,
                p.method       AS permissionMethod
            FROM ia_users u
            JOIN ia_staff s           ON s.id = u.staff_id
            LEFT JOIN ia_user_roles ur ON ur.user_id = u.id
            LEFT JOIN ia_roles r       ON r.id = ur.role_id AND r.is_active = true
            LEFT JOIN ia_permissions p ON p.role_id = r.id
            WHERE u.id = :userId
              AND u.is_active = true
            """, nativeQuery = true)
    List<UserWithRolesRow> findDetailsByUserId(@Param("userId") UUID userId);

    @Query(value = """
            SELECT u.id FROM ia_users u
            JOIN ia_user_roles ur ON ur.user_id = u.id
            JOIN ia_roles r ON r.id = ur.role_id
            WHERE r.name = :roleName AND u.is_active = true
            """, nativeQuery = true)
    List<UUID> findActiveUserIdsByRole(@Param("roleName") String roleName);
}
