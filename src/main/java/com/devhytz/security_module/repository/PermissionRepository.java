package com.devhytz.security_module.repository;

import com.devhytz.security_module.entity.Permission;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    boolean existsByUrlAndMethod(String url, String method);

    boolean existsByUrlAndMethodAndIdNot(String url, String method, Long id);

    @Query("""
            SELECT DISTINCT p 
            FROM Permission p 
            JOIN p.rolePermissions rp 
            JOIN rp.role r 
            JOIN r.userRoles ur 
            WHERE ur.user.id = :userId 
              AND UPPER(p.method) = UPPER(:method) 
              AND p.url = :url
            """)
    List<Permission> findByUserIdAndMethodAndUrl(@Param("userId") Long userId, @Param("method") String method, @Param("url") String url);
    
}