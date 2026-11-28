package com.devhytz.security_module.service;

import com.devhytz.security_module.dto.permission.PermissionRequestDTO;
import com.devhytz.security_module.dto.permission.PermissionResponseDTO;
import com.devhytz.security_module.entity.Permission;
import com.devhytz.security_module.exception.ApplicationException;
import com.devhytz.security_module.exception.ErrorCase;
import com.devhytz.security_module.mapper.PermissionMapper;
import com.devhytz.security_module.repository.PermissionRepository;
import com.devhytz.security_module.repository.RolePermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionMapper permissionMapper;

    public PermissionResponseDTO create(PermissionRequestDTO dto) {
        if (permissionRepository.existsByUrlAndMethod(dto.getUrl(), dto.getMethod())) {
            throw new ApplicationException(ErrorCase.ALREADY_EXISTS, "Ya existe un permiso con esa url y método");
        }

        Permission permission = permissionMapper.toEntity(dto);

        return permissionMapper.toResponseDTO(permissionRepository.save(permission));
    }

    public List<PermissionResponseDTO> findAll() {
        return permissionMapper.toResponseDTOList(permissionRepository.findAll());
    }

    public PermissionResponseDTO findById(Long id) {
        return permissionMapper.toResponseDTO(findEntityById(id));
    }

    public PermissionResponseDTO update(Long id, PermissionRequestDTO dto) {

        Permission permission = findEntityById(id);

        if (permissionRepository.existsByUrlAndMethodAndIdNot(dto.getUrl(), dto.getMethod(), id)) {
            throw new ApplicationException(ErrorCase.ALREADY_EXISTS, "Ya existe un permiso con esa url y método");
        }

        permissionMapper.updateEntity(dto, permission);

        return permissionMapper.toResponseDTO(permissionRepository.save(permission));
    }

    public void delete(Long id) {
        Permission permission = findEntityById(id);

        if (rolePermissionRepository.existsByPermissionId(id)) {
            throw new ApplicationException(ErrorCase.INVALID_OPERATION, "No se puede eliminar un permiso que está asignado");
        }

        permissionRepository.delete(permission);
    }

    private Permission findEntityById(Long id) {
        return permissionRepository.findById(id).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND, "Permiso no encontrado"));
    }

    public boolean hasPermission(Long userId, String httpMethod, String requestUrl) {

        String normalizedUrl = normalizeUrl(requestUrl); // Normalizamos la ruta

        
        // Aplicamos la consulta que se realizó en el repositorio
        return permissionRepository.findByUserIdAndMethodAndUrl(userId,httpMethod.toUpperCase(), normalizedUrl)
                .stream()
                .findAny()
                .isPresent();
    }

    private String normalizeUrl(String requestUrl) {
        return requestUrl.replaceAll("(?i)(?<=/)(?:\\d+|[a-f0-9]{24})(?=/|$)", "{id}");
    }

}