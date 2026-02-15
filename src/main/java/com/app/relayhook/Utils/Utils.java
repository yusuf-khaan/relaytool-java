package com.app.relayhook.Utils;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

public final class Utils {

    private Utils() {} 

    public static Long getCurrentUserId() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            throw new IllegalStateException("No request context available");
        }
        HttpServletRequest request = attrs.getRequest();
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("userId not set in request");
        }
        return (Long) userId;
    }
}