package com.hc.util;

import com.hc.entity.User;
import com.hc.handler.security.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    public static User getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            return loginUser.getUser();
        }
        return null;
    }

    public static Long getUserId() {
        User user = getLoginUser();
        return user != null ? user.getId() : null;
    }
}
