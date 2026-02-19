package ru.nelology.diplom.cloud_filestorage.controller;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.nelology.diplom.cloud_filestorage.dto.JwtResponse;
import ru.nelology.diplom.cloud_filestorage.dto.LoginRequest;
import ru.nelology.diplom.cloud_filestorage.exception.InvalidInputParameterException;
import ru.nelology.diplom.cloud_filestorage.service.RevokenTokenServiceImpl;
import ru.nelology.diplom.cloud_filestorage.service.UserDetailsServiceImpl;

@RestController
@RequestMapping("/cloud")
@RequiredArgsConstructor
public class AuthController {

    private final UserDetailsServiceImpl userDetailsService;
    private final RevokenTokenServiceImpl rvService;
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) throws InvalidInputParameterException {
        if (request == null) throw new InvalidInputParameterException("Login request is absent");
        String requestedLogin = request.getLogin();
        String requestedPassword = request.getPassword();
        logger.info("User {} is trying to log in", requestedLogin);
        String token = userDetailsService.login(requestedLogin, requestedPassword);
        logger.info("User {} logged in", requestedLogin);
        return ResponseEntity.ok(new JwtResponse(token).toFrontEnd());
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("auth-token") String token, Authentication authentication) {
        rvService.saveRevokedToken(token);
        logger.info("User {} logged out", authentication.getName());
        return ResponseEntity.ok().build();
    }
}
