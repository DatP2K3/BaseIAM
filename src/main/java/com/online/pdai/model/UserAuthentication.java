package com.online.pdai.model;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.CollectionUtils;

import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = false)
public class UserAuthentication extends UsernamePasswordAuthenticationToken {
    private final boolean isRoot;
    private final Set<String> grantedPermissions;

    public UserAuthentication(
            Object principal, Object credentials, Collection<? extends GrantedAuthority> authorities, boolean isRoot) {
        super(principal, credentials, authorities);
        this.isRoot = isRoot;
        this.grantedPermissions = CollectionUtils.isEmpty(authorities)
                ? Collections.emptySet()
                : authorities.stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
    }

    public boolean isRoot() {
        return isRoot;
    }

    public Set<String> getGrantedPermissions() {
        return this.grantedPermissions;
    }
}
