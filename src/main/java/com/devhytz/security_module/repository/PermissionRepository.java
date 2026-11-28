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
            SELECT DISTINCT p -- Obtiene permisos sin duplicados
            FROM Permission p -- de la tabla de permisos
            JOIN p.rolePermissions rp --encuentra las aginaciones de roles relacionadas con cada permiso
            JOIN rp.role r -- accede al rol asociado a cada asignacion, ahora se puede consultar info del rol
            JOIN r.userRoles ur -- accede a los usuarios asociados mediante la entidad intermedia
            WHERE ur.user.id = :userId --se buscan los permisos relacionados al usuario de ese id
              AND UPPER(p.method) = UPPER(:method) -- se toman los metodos que coincidas
              AND p.url = :url
            """)
    List<Permission> findByUserIdAndMethodAndUrl(
            @Param("userId") Long userId,
            @Param("method") String method,
            @Param("url") String url
    );
    
}