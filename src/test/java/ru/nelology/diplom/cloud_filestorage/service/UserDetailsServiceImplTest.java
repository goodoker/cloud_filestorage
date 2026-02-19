package ru.nelology.diplom.cloud_filestorage.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import ru.nelology.diplom.cloud_filestorage.exception.InvalidInputParameterException;
import ru.nelology.diplom.cloud_filestorage.jwt.JwtUtils;
import ru.nelology.diplom.cloud_filestorage.model.Authority;
import ru.nelology.diplom.cloud_filestorage.model.User;
import ru.nelology.diplom.cloud_filestorage.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

public class UserDetailsServiceImplTest {
    @Mock
    UserRepository userRepository;
    @Mock
    JwtUtils jwtUtils;
    @Mock
    AuthenticationManager authenticationManager;
    @Mock
    Authentication authentication;

    @InjectMocks
    UserDetailsServiceImpl userDetailsService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void loginPostiveTest() {
        //arrange
        User user = new User(1L, "user", "password", List.of(new Authority(1L, "ROLE_USER")));
        Mockito.when(authenticationManager.authenticate(any()))
                .thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated())
                .thenReturn(true);
        Mockito.when(userRepository.findByUsername(anyString()))
                .thenReturn(Optional.of(user));
        //act
        userDetailsService.login("user", "password");

        //assert
        Mockito.verify(jwtUtils).generateToken(user);
    }

    @Test
    public void loginNegatveTest() {
        //arrange
        User user = new User(1L, "user", "password", List.of(new Authority(1L, "ROLE_USER")));
        Mockito.when(authenticationManager.authenticate(any()))
                .thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated())
                .thenReturn(false);

        //act
        String result = userDetailsService.login("user", "password");

        //act + assert
        Assertions.assertNull(result);
    }

    @Test
    public void loginEmptyLoginOrPasswordTest() {
        //act + assert
        Assertions.assertThrows(InvalidInputParameterException.class, () -> {
            userDetailsService.login("", "password");
        });
        Assertions.assertThrows(InvalidInputParameterException.class, () -> {
            userDetailsService.login("user", "");
        });
    }
}
