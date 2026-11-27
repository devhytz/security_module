package com.devhytz.security_module.service;


import com.devhytz.security_module.dto.session.SessionRequestDTO;
import com.devhytz.security_module.dto.session.SessionResponseDTO;
import com.devhytz.security_module.entity.Session;
import com.devhytz.security_module.entity.User;
import com.devhytz.security_module.exception.ApplicationException;
import com.devhytz.security_module.exception.ErrorCase;
import com.devhytz.security_module.mapper.SessionMapper;
import com.devhytz.security_module.repository.SessionRepository;
import com.devhytz.security_module.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final SessionMapper sessionMapper;

    public SessionResponseDTO create(Long userId, SessionRequestDTO dto) {

        User user = findUser(userId);

        if (sessionRepository.existsByToken(dto.getToken())) {
            throw new ApplicationException(ErrorCase.ALREADY_EXISTS, "El token ya está registrado");
        }

        Session session = sessionMapper.toEntity(dto);
        session.setUser(user);

        Session savedSession = sessionRepository.save(session);

        return sessionMapper.toResponseDTO(savedSession);

    }

    public List<SessionResponseDTO> findAllByUserId(Long userId) {

        findUser(userId);

        List<Session> sessions = sessionRepository.findAllByUserId(userId);

        return sessionMapper.toResponseDTOList(sessions);
    }

    public SessionResponseDTO findById(Long userId, Long sessionId) {

        return sessionMapper.toResponseDTO(findSession(userId, sessionId));
    }

    public SessionResponseDTO update(Long userId, Long sessionId, SessionRequestDTO dto) {

        Session session = findSession(userId, sessionId);

        if (sessionRepository.existsByTokenAndIdNot(dto.getToken(), sessionId)) {

            throw new ApplicationException(ErrorCase.ALREADY_EXISTS, "El token ya está registrado");

        }

        sessionMapper.updateEntity(dto, session);

        Session updatedSession = sessionRepository.save(session);

        return sessionMapper.toResponseDTO(updatedSession);
    }

    public void delete(Long userId, Long sessionId) {

        sessionRepository.delete(findSession(userId, sessionId));

    }

    private User findUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND,"Usuario no encontrado con id: " + userId));
    }

    private Session findSession(Long userId, Long sessionId) {

        return sessionRepository.findByIdAndUserId(sessionId, userId).orElseThrow(() -> new ApplicationException(ErrorCase.NOT_FOUND,"Sesión no encontrada para este usuario"));

    }
}