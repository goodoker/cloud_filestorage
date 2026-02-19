package ru.nelology.diplom.cloud_filestorage.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.nelology.diplom.cloud_filestorage.dto.ErrorResponse;
import ru.nelology.diplom.cloud_filestorage.service.RevokenTokenServiceImpl;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtils jwtUtils;
    private final RevokenTokenServiceImpl revokenTokenService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        final String jwt = request.getHeader("auth-token");
        if (jwt != null) {
            boolean isRevoked = revokenTokenService.isTokenRevoked(jwt);
            boolean isValid = jwtUtils.isTokenValid(jwt);

            if (!isValid || isRevoked) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                ErrorResponse errorResponse = new ErrorResponse("Unauthorized Request");
                logger.error("Token revoked or invalid");
                response.getWriter().write(errorResponse.toString());
                return;
            }
            try {
                String username = jwtUtils.extractUsername(jwt);
                List<String> stringAuthorityList = jwtUtils.extractAuthorities(jwt);
                Collection<? extends GrantedAuthority> grantedAuthorityCollecion = stringAuthorityList
                        .stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                grantedAuthorityCollecion);
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        filterChain.doFilter(request, response);
    }
}

