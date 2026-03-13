package com.online.pdai.config;

import java.io.IOException;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.online.pdai.model.UserAuthentication;
import com.online.pdai.model.UserAuthority;
import com.online.pdai.service.AuthService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class CustomAuthenticationFilter extends OncePerRequestFilter {
    private final AuthService authService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        log.info("CustomAuthenticationFilter");
        SecurityContext securityContext = SecurityContextHolder.getContext();
        JwtAuthenticationToken authentication = (JwtAuthenticationToken) securityContext.getAuthentication();
        Jwt token = authentication.getToken();

        Boolean isRoot = Boolean.FALSE;

        Optional<UserAuthority> optionalUserAuthority = enrichAuthority(token);
        Set<SimpleGrantedAuthority> grantedPermissions = new HashSet<>();

        UserAuthority userAuthority;
        if (optionalUserAuthority.isPresent()) {
            userAuthority = optionalUserAuthority.get();
            isRoot = userAuthority.getIsRoot();

            if (userAuthority.getGrantedPermissions() != null) {
                for (String permission : userAuthority.getGrantedPermissions()) {
                    grantedPermissions.add(new SimpleGrantedAuthority(permission));
                }
            }
        }

        String username = token.getClaimAsString("sub");

        User principal = new User(username, "", grantedPermissions);
        AbstractAuthenticationToken auth = new UserAuthentication(principal, token, grantedPermissions, isRoot);
        SecurityContextHolder.getContext().setAuthentication(auth);
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();

        return !(authentication instanceof JwtAuthenticationToken);
    }

    private Optional<UserAuthority> enrichAuthority(Jwt token) {
        String username = token.getClaimAsString("sub");
        return Optional.ofNullable(authService.getUserAuthority(username));
    }
}
