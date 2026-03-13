package com.online.pdai.service.impl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.online.pdai.config.JwtProperties;
import com.online.pdai.config.TokenProvider;
import com.online.pdai.dto.request.LoginRequest;
import com.online.pdai.dto.request.RefreshTokenRequest;
import com.online.pdai.dto.response.TokenDTO;
import com.online.pdai.entity.Permission;
import com.online.pdai.entity.Role;
import com.online.pdai.entity.RolePermission;
import com.online.pdai.entity.User;
import com.online.pdai.entity.UserRole;
import com.online.pdai.exception.PDAIError;
import com.online.pdai.exception.PDAIException;
import com.online.pdai.model.UserAuthority;
import com.online.pdai.repository.PermissionRepository;
import com.online.pdai.repository.RolePermissionRepository;
import com.online.pdai.repository.RoleRepository;
import com.online.pdai.repository.UserRepository;
import com.online.pdai.repository.UserRoleRepository;
import com.online.pdai.service.AuthService;
import com.online.pdai.support.enums.EntityStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final JwtProperties jwtProperties;
    private final TokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionRepository permissionRepository;

    @Override
    public TokenDTO loginPDAI(LoginRequest request) {
        User user = this.userRepository
                .findByUserNameAndStatus(request.getUserName(), EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.USER_NOT_EXISTED));
        if (!this.passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new PDAIException(PDAIError.UNAUTHENTICATED);
        }

        String accessToken = generateToken(user, false, false);
        String refreshToken = generateToken(user, false, true);

        return TokenDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public TokenDTO refreshToken(RefreshTokenRequest request) {
        String userName = this.tokenProvider.getUserName(request.getRefreshToken());
        User user = this.userRepository
                .findByUserNameAndStatus(userName, EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.USER_NOT_EXISTED));

        String accessToken = generateToken(user, false, false);
        String refreshToken = generateToken(user, false, true);

        return TokenDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public UserAuthority getUserAuthority(String username) {
        User user = this.userRepository
                .findByUserNameAndStatus(username, EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.USER_NOT_EXISTED));
        UserRole userRole = this.userRoleRepository
                .findByUserIdAndStatus(user.getId(), EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.USER_ROLE_NOT_EXISTED));
        Role role = this.roleRepository
                .findByIdAndStatus(userRole.getRoleId(), EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.ROLE_NOT_EXISTED));
        boolean isRoot = role.isRoot();
        List<RolePermission> rolePermissions =
                this.rolePermissionRepository.findByRoleIdAndStatus(userRole.getRoleId(), EntityStatus.ACTIVE);
        List<UUID> permissionIds =
                rolePermissions.stream().map(RolePermission::getPermissionId).toList();
        List<Permission> permissions =
                this.permissionRepository.findAllByIdInAndStatus(permissionIds, EntityStatus.ACTIVE);
        List<String> grantedPermissions = List.of();
        if (permissions != null && !permissions.isEmpty()) {
            grantedPermissions = permissions.stream()
                    .filter(Objects::nonNull)
                    .map(permission -> permission.getResourceCode() + "." + permission.getScope())
                    .toList();
        }
        return UserAuthority.builder()
                .userId(user.getId())
                .isRoot(isRoot)
                .grantedPermissions(grantedPermissions)
                .build();
    }

    public String generateToken(User user, boolean isForgotPassword, boolean isRefresh) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.RS256);
        JWTClaimsSet.Builder claimsBuilder = new JWTClaimsSet.Builder()
                .subject(user.getUserName())
                .issuer("pdao.com")
                .issueTime(new Date())
                .jwtID(UUID.randomUUID().toString())
                .claim("userId", user.getId());
        if (!isRefresh) {
            Date expirationTime = new Date(Instant.now()
                    .plus(this.jwtProperties.getValidDuration(), ChronoUnit.SECONDS)
                    .toEpochMilli());
            if (isForgotPassword) {
                expirationTime =
                        new Date(Instant.now().plus(15, ChronoUnit.MINUTES).toEpochMilli());
            }

            claimsBuilder.expirationTime(expirationTime);
        }
        JWTClaimsSet jwtClaimsSet = claimsBuilder.build();
        JWSObject jwsObject = new JWSObject(header, new Payload(jwtClaimsSet.toJSONObject()));
        RSASSASigner signer = new RSASSASigner(this.tokenProvider.getKeyPair().getPrivate());
        try {
            jwsObject.sign(signer);
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new PDAIException(PDAIError.CAN_NOT_CREATE_TOKEN);
        }
    }
}
