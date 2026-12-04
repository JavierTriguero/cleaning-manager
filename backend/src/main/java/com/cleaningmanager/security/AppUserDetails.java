package com.cleaningmanager.security;

import com.cleaningmanager.user.Role;
import com.cleaningmanager.user.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Principal de Spring Security que ademas expone el id del usuario, de forma que los
 * controladores puedan filtrar por propietario sin volver a consultar la base de datos.
 */
public record AppUserDetails(
        Long id,
        String username,
        String passwordHash,
        String displayName,
        Set<Role> roles,
        boolean enabled
) implements UserDetails {

    /** Principal completo, con el hash de la contrasena: solo para el flujo de login. */
    public static AppUserDetails from(User user) {
        return new AppUserDetails(
                user.getId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getDisplayName(),
                Set.copyOf(user.getRoles()),
                user.isEnabled()
        );
    }

    /** Principal reconstruido desde el token, sin credenciales en memoria. */
    public static AppUserDetails fromClaims(Long id, String username, String displayName, List<String> roleNames) {
        Set<Role> parsed = roleNames.isEmpty()
                ? Collections.emptySet()
                : EnumSet.copyOf(roleNames.stream().map(Role::valueOf).toList());
        return new AppUserDetails(id, username, "", displayName, Set.copyOf(parsed), true);
    }

    public boolean hasRole(Role role) {
        return roles.contains(role);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(role.authority()))
                .toList();
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    // Una cuenta desactivada (empleado dado de baja) no puede hacer login. Los tokens ya
    // emitidos siguen valiendo hasta que caducan: ver la nota de JwtService.
    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
