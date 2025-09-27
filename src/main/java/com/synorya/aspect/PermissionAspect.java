package com.synorya.aspect;

import com.synorya.annotation.RequirePermission;
import com.synorya.model.User;
import com.synorya.service.AccessControlService;
import com.synorya.service.UserService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PermissionAspect {

    @Autowired
    private AccessControlService accessControlService;

    @Autowired
    private UserService userService;

    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("User not authenticated");
        }

        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new SecurityException("User not found"));

        boolean hasPermission = accessControlService.hasPermission(user, requirePermission.value());

        if (!hasPermission) {
            throw new SecurityException("Insufficient permissions: " + requirePermission.value());
        }

        return joinPoint.proceed();
    }
}
