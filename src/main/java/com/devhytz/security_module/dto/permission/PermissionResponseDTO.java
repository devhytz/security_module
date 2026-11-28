package com.devhytz.security_module.dto.permission;

import lombok.Value;

@Value
public class PermissionResponseDTO {

    Long id;
    String url;
    String method;
    
}