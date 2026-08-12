package com.erp.erp_backend.user.repository;

import com.erp.erp_backend.common.enums.RoleType;
import com.erp.erp_backend.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(RoleType role);

    List<User> findByManagerId(Long managerId);

    List<User> findByDepartmentId(Long departmentId);

    /** Used for company-wide broadcast notifications ("everyone"). */
    List<User> findByActiveTrue();
}
