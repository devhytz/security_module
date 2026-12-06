package com.devhytz.security_module.authorization;

import com.devhytz.security_module.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
@RequiredArgsConstructor

// Esta clase significa que se esta creando mi propio mecanismo para decidir si una petición
// esta permitida o denegada
// en lugar de despender únicamente de reglas estaticas como: .hasRole("ADMIN")
// lo que se hace es que se consulta dinamicamente los permisos en la base de datos
public class DynamicAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    private final PermissionService permissionService;

    // El context basicamente es la petición que se desea hacer, la url y el método

    @Override
    public AuthorizationResult authorize(Supplier<? extends Authentication> authenticationSupplier, RequestAuthorizationContext context) {

        // El authenticationSupplier es un caja que se abre y se saca un objeto
        // en el cual se obtiene el usuario de la petición
        // entonces por ejemplo se obtiene .isAuthenticated -> Spring considera si esta autenticado o no (true o false)

        Authentication authentication = authenticationSupplier.get();

        if (authentication == null || !authentication.isAuthenticated()) {

            return new AuthorizationDecision(false);
        }

        Long userId;

        try { userId = Long.valueOf(authentication.getName());
        } catch (NumberFormatException exception) {
            return new AuthorizationDecision(false);
        }

        String method = context.getRequest().getMethod();

        String url = context.getRequest().getRequestURI();

        boolean permitted = permissionService.hasPermission(userId, method, url);

        return new AuthorizationDecision(permitted);
        
    }
}