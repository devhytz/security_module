package com.devhytz.security_module.service;

import com.devhytz.security_module.dto.rolepermission.AssignPermissionRequestDTO;
import com.devhytz.security_module.dto.rolepermission.PermissionRoleResponseDTO;
import com.devhytz.security_module.dto.rolepermission.RolePermissionResponseDTO;
import com.devhytz.security_module.entity.Permission;
import com.devhytz.security_module.entity.Role;
import com.devhytz.security_module.entity.RolePermission;
import com.devhytz.security_module.exception.ApplicationException;
import com.devhytz.security_module.exception.ErrorCase;
import com.devhytz.security_module.mapper.RolePermissionMapper;
import com.devhytz.security_module.repository.PermissionRepository;
import com.devhytz.security_module.repository.RolePermissionRepository;
import com.devhytz.security_module.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RolePermissionService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final RolePermissionMapper rolePermissionMapper;

    @Transactional
    public RolePermissionResponseDTO assign(AssignPermissionRequestDTO dto) {

        Role role = roleRepository.findById(dto.getRoleId()).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND, "Rol no encontrado"));

        Permission permission = permissionRepository.findById(dto.getPermissionId()).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND, "Permiso no encontrado"));

        if (rolePermissionRepository.existsByRoleIdAndPermissionId(dto.getRoleId(),dto.getPermissionId())) {
            throw new ApplicationException(ErrorCase.ALREADY_EXISTS, "El rol ya tiene asignado ese permiso");
        }

        RolePermission rolePermission = new RolePermission();
        rolePermission.setRole(role);
        rolePermission.setPermission(permission);

        return rolePermissionMapper.toResponseDTO(rolePermissionRepository.save(rolePermission));
    }

    @Transactional(readOnly = true)
    public List<RolePermissionResponseDTO> findAll() {
        return rolePermissionMapper.toResponseDTOList(rolePermissionRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<RolePermissionResponseDTO> findByRoleId(Long roleId) {
        return rolePermissionMapper.toResponseDTOList(rolePermissionRepository.findAllByRoleId(roleId)
        );
    }

    @Transactional(readOnly = true)
    public List<PermissionRoleResponseDTO> findByPermissionId(Long permissionId) {
        return rolePermissionMapper.toPermissionRoleResponseDTOList(rolePermissionRepository.findAllByPermissionId(permissionId));
    }

    @Transactional
    public void delete(Long roleId, Long permissionId) {
        RolePermission rolePermission = findAssignment(roleId, permissionId);

        rolePermissionRepository.delete(rolePermission);
    }

    private RolePermission findAssignment(Long roleId, Long permissionId) {
        return rolePermissionRepository.findByRoleIdAndPermissionId(roleId, permissionId).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND, "Asignación de permiso no encontrada"));
    }
}