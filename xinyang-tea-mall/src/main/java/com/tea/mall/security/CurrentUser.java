package com.tea.mall.security;

import com.tea.mall.entity.User;

public class CurrentUser {
    private static final ThreadLocal<User> USER_HOLDER = new ThreadLocal<>();

    public static void set(User user) {
        USER_HOLDER.set(user);
    }

    public static User get() {
        return USER_HOLDER.get();
    }

    public static Long getUserId() {
        User user = get();
        return user == null ? null : user.getId();
    }

    public static boolean isAdmin() {
        User user = get();
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    public static void clear() {
        USER_HOLDER.remove();
    }
}
