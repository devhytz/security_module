package com.devhytz.security_module.controller;


import com.devhytz.security_module.dto.user.CreateUserDTO;
import com.devhytz.security_module.dto.user.UpdateUserDTO;
import com.devhytz.security_module.dto.user.UserResponseDTO;
import com.devhytz.security_module.dto.user.UserSessionsResponseDTO;
import com.devhytz.security_module.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/users") // -> Ruta del endpoint
@RequiredArgsConstructor
public class UserController {

    private final UserService userService; // -> Inversión de dependencias

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO create(@Valid @RequestBody CreateUserDTO dto) {
        return userService.create(dto);
    }

    @GetMapping
    public List<UserResponseDTO> findAll() {
        return userService.findAll();
    }

    @GetMapping("/{id}")
    public UserResponseDTO findById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PutMapping("/{id}")
    public UserResponseDTO update(@PathVariable Long id, @Valid @RequestBody UpdateUserDTO dto) {
        return userService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }

    @GetMapping("/{id}/detail-with-sessions")
    public UserSessionsResponseDTO findByIdAndSessions(@PathVariable Long id) {

        return userService.findByIdAndSessions(id);
        
    }
}