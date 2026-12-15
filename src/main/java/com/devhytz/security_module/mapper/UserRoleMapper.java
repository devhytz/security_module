package com.devhytz.security_module.mapper;

import com.devhytz.security_module.dto.role.RoleUserResponseDTO;
import com.devhytz.security_module.dto.user.UserResponseDTO;
import com.devhytz.security_module.dto.userrole.UserRoleResponseDTO;
import com.devhytz.security_module.entity.User;
import com.devhytz.security_module.entity.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class UserRoleMapper {

    private final RoleMapper roleMapper;

    public UserRoleResponseDTO toResponseDTO(UserRole userRole) {

        return new UserRoleResponseDTO(
                userRole.getId(),
                userRole.getUser().getId(),
                roleMapper.toResponseDTO(userRole.getRole())
        );

    }

    public List<UserRoleResponseDTO> toResponseDTOList(List<UserRole> userRoles) {

        return userRoles.stream()
                .map(this::toResponseDTO)
                .toList();

    }

    public RoleUserResponseDTO toRoleUserResponseDTO(UserRole userRole) {

        User user = userRole.getUser();

        return new RoleUserResponseDTO(
                userRole.getId(),
                userRole.getRole().getId(),
                new UserResponseDTO(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.isTwoFactorEnabled()
                )
        );

    }

    public List<RoleUserResponseDTO> toRoleUserResponseDTOList(List<UserRole> userRoles) {

        return userRoles.stream()
                .map(this::toRoleUserResponseDTO)
                .toList();
                
    }

}