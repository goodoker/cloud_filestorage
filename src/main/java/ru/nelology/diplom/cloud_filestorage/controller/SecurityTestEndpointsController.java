package ru.nelology.diplom.cloud_filestorage.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

/*Тестовый контроллер для проверки Authorities*/

@RestController
public class SecurityTestEndpointsController {

    @GetMapping("/protected1")
    @PreAuthorize("hasAuthority('authority1')")
    public String protectedEndpoint1(Authentication authentication) {
        String username = authentication.getName();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        return username + "  " + authorities.toString();
    }

    @GetMapping("/protected2")
    @PreAuthorize("hasAuthority('authority2')")
    public String protectedEndpoint2(Authentication authentication) {
        String username = authentication.getName();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        return username + "  " + authorities.toString();
    }

    @GetMapping("/protecteda")
    @PreAuthorize("hasRole('ADMIN')")
    public String protectedEndpointA(Authentication authentication) {
        String username = authentication.getName();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        return username + "  " + authorities.toString();
    }
}
