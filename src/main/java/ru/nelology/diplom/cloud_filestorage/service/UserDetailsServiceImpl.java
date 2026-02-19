package ru.nelology.diplom.cloud_filestorage.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.nelology.diplom.cloud_filestorage.exception.InvalidInputParameterException;
import ru.nelology.diplom.cloud_filestorage.jwt.JwtUtils;
import ru.nelology.diplom.cloud_filestorage.model.SecurityUser;
import ru.nelology.diplom.cloud_filestorage.model.User;
import ru.nelology.diplom.cloud_filestorage.repository.UserRepository;

import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    public UserDetailsServiceImpl(UserRepository userRepository, JwtUtils jwtUtils, @Lazy AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils;
        this.authenticationManager = authenticationManager;
    }

    public String login(String login, String password) {

        if (login.trim().equals("")) throw new InvalidInputParameterException("Login is empty");
        if (password.trim().equals("")) throw new InvalidInputParameterException("Password is empty");

        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(login, password));
        if (authentication.isAuthenticated()) {
            User user = userRepository.findByUsername(login).get();
            return jwtUtils.generateToken(user);
        }
        return null;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.info("Loading data from database for user {}", username);
        Optional<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isPresent()) {
            SecurityUser securityUser = new SecurityUser(userOptional.get());
            return securityUser;
        }
        logger.error("User {} not found", username);
        throw new UsernameNotFoundException("User not found");
    }
}
