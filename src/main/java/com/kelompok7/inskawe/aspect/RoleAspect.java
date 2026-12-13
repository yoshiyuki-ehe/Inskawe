package com.kelompok7.inskawe.aspect;

import org.springframework.security.access.AccessDeniedException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.kelompok7.inskawe.common.RequiredRole;
import com.kelompok7.inskawe.models.UserData;
import com.kelompok7.inskawe.repositories.AccountRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Aspect
@Component
public class RoleAspect {
    
    @Autowired
    AccountRepository acccountRepository;

    @Pointcut("@annotation(requiredRole)")
    public void methodRequiresRole(RequiredRole requiredRole) {};

    @Before(value = "methodRequiresRole(requiredRole)", argNames = "requiredRole")
    public void checkRole(RequiredRole requiredRole) throws Exception {
        if(!currentUserHasRequiredRole(requiredRole)){
            throw new AccessDeniedException("You dont have premission");
        }
    }

    public boolean currentUserHasRequiredRole(RequiredRole requiredRole) throws Exception {
        Set<String> roles = new HashSet<>(Arrays.asList(requiredRole.roles()));

        // General User (All user can access)
        if(roles.contains("*")) return true;

        ServletRequestAttributes reqAttributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = reqAttributes.getRequest();
        HttpSession session = request.getSession(true);
        
        Object sessionUserId = session.getAttribute("userId");

        if(sessionUserId == null) 
            throw new Exception("Session id is null");

        Long userId = Long.parseLong(String.valueOf(sessionUserId));

        UserData userData = acccountRepository.findByUserId(userId).orElse(null);

        if(userData == null || !roles.contains(userData.getRole())) 
            return false;

        return true;
    }
}
