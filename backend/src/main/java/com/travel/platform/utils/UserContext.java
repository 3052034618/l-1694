package com.travel.platform.utils;

import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

@Component
public class UserContext {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private HttpServletRequest request;

    public Long getCurrentUserId() {
        String token = getTokenFromRequest();
        if (StrUtil.isBlank(token)) {
            return null;
        }
        return jwtUtil.getUserIdFromToken(token);
    }

    public String getCurrentUsername() {
        String token = getTokenFromRequest();
        if (StrUtil.isBlank(token)) {
            return null;
        }
        return jwtUtil.getUsernameFromToken(token);
    }

    public String getCurrentUserRole() {
        String token = getTokenFromRequest();
        if (StrUtil.isBlank(token)) {
            return null;
        }
        return jwtUtil.getRoleFromToken(token);
    }

    private String getTokenFromRequest() {
        String header = request.getHeader("Authorization");
        if (StrUtil.isNotBlank(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
