package com.devhytz.security_module.dto.user;

import java.util.List;

import com.devhytz.security_module.dto.session.SessionResponseDTO;

import lombok.Value;

@Value 
public class UserSessionsResponseDTO {

    Long id;
    String name;
    String email;
    List<SessionResponseDTO> sessions;
    
}
