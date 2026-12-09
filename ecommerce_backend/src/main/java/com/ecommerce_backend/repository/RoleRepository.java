package com.ecommerce_backend.repository;

import com.ecommerce_backend.entity.Role;
import com.ecommerce_backend.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
