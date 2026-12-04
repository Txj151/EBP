package com.ebp.common.context;

public final class UserContext {

    private static final ThreadLocal<Long> CURRENT_USER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void setUserId(long userId) {
        CURRENT_USER.set(userId);
    }

    public static long getUserId() {
        Long userId = CURRENT_USER.get();
        return userId == null ? 0L : userId;
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
