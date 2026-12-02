package com.dripclub.api.util;

import com.dripclub.api.security.UsuarioPrincipal;
import org.springframework.security.core.Authentication;

public final class AutorizacionHelper {

    private AutorizacionHelper() {
    }

    public static boolean esAdmin(Authentication authentication) {
        return tieneRol(authentication, "ADMIN");
    }

    public static boolean esEmpleado(Authentication authentication) {
        return tieneRol(authentication, "EMPLEADO");
    }

    private static boolean tieneRol(Authentication authentication, String rol) {
        return authentication != null
                && authentication.getPrincipal() instanceof UsuarioPrincipal principal
                && rol.equalsIgnoreCase(principal.getRol());
    }

    public static boolean esMismoUsuario(Long idUsuario, Authentication authentication) {
        return idUsuario != null && authentication != null
                && authentication.getPrincipal() instanceof UsuarioPrincipal principal
                && idUsuario.equals(principal.getIdUsuario());
    }

    public static boolean esAdminODueno(Long idUsuario, Authentication authentication) {
        return esAdmin(authentication) || esMismoUsuario(idUsuario, authentication);
    }
}