package com.pms.aspect;

import com.pms.annotation.RequiresRoles;
import com.pms.entity.SysRole;
import com.pms.entity.SysUser;
import com.pms.service.SysRoleService;
import com.pms.service.SysUserRoleService;
import com.pms.service.SysUserService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;
import java.util.stream.Collectors;

@Aspect
@Component
public class RoleCheckAspect {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysUserRoleService sysUserRoleService;

    @Autowired
    private SysRoleService sysRoleService;

    @Around("@annotation(com.pms.annotation.RequiresRoles)")
    public Object checkRoles(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresRoles requiresRoles = method.getAnnotation(RequiresRoles.class);

        String[] requiredRoles = requiresRoles.value();
        if (requiredRoles == null || requiredRoles.length == 0) {
            return joinPoint.proceed();
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
            return com.pms.common.Result.error(401, "未登录或token无效");
        }

        String username = authentication.getName().toString();
        if (username == null || username.isEmpty()) {
            return com.pms.common.Result.error(401, "未登录或token无效");
        }

        List<String> userRoles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.startsWith("ROLE_") ? role.substring(5) : role)
                .collect(Collectors.toList());

        boolean hasPermission = false;
        for (String requiredRole : requiredRoles) {
            if (userRoles.contains(requiredRole)) {
                hasPermission = true;
                break;
            }
        }

        if (!hasPermission) {
            return com.pms.common.Result.error(403, "权限不足");
        }

        return joinPoint.proceed();
    }
}
