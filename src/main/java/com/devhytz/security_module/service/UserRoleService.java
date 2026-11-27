package com.devhytz.security_module.service;

import com.devhytz.security_module.dto.userrole.AssignRoleRequestDTO;
import com.devhytz.security_module.dto.role.RoleUserResponseDTO;
import com.devhytz.security_module.dto.userrole.UserRoleResponseDTO;
import com.devhytz.security_module.entity.Role;
import com.devhytz.security_module.entity.User;
import com.devhytz.security_module.entity.UserRole;
import com.devhytz.security_module.exception.ApplicationException;
import com.devhytz.security_module.exception.ErrorCase;
import com.devhytz.security_module.mapper.UserRoleMapper;
import com.devhytz.security_module.repository.RoleRepository;
import com.devhytz.security_module.repository.UserRepository;
import com.devhytz.security_module.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserRoleService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRoleMapper userRoleMapper;

    @Transactional
    public UserRoleResponseDTO assign(AssignRoleRequestDTO dto) {

        User user = userRepository.findById(dto.getUserId()).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND, "Usuario no encontrado"));

        Role role = roleRepository.findById(dto.getRoleId()).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND, "Rol no encontrado"));

        if (userRoleRepository.existsByUserIdAndRoleId(dto.getUserId(), dto.getRoleId())) {
            throw new ApplicationException(ErrorCase.ALREADY_EXISTS, "El usuario ya tiene asignado ese rol");
        }

        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);

        return userRoleMapper.toResponseDTO(userRoleRepository.save(userRole));

    }

    @Transactional(readOnly = true)
    public List<UserRoleResponseDTO> findAll() {
        return userRoleMapper.toResponseDTOList(userRoleRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<UserRoleResponseDTO> findByUserId(Long userId) {
        return userRoleMapper.toResponseDTOList(userRoleRepository.findAllByUserId(userId));
    }

    @Transactional(readOnly = true)
    public List<RoleUserResponseDTO> findByRoleId(Long roleId) {
        return userRoleMapper.toRoleUserResponseDTOList(userRoleRepository.findAllByRoleId(roleId));
    }

    @Transactional
    public void delete(Long userId, Long roleId) {
        UserRole userRole = findAssignment(userId, roleId);

        userRoleRepository.delete(userRole);
    }

    private UserRole findAssignment(Long userId, Long roleId) {
        return userRoleRepository.findByUserIdAndRoleId(userId, roleId).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND, "Asignación de rol no encontrada"));
    }
}