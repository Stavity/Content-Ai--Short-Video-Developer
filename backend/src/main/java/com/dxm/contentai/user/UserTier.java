package com.dxm.contentai.user;

public enum UserTier {
    FREE(30),
    PRO(1500);

    private final int monthlyQuota;

    UserTier(int monthlyQuota) {
        this.monthlyQuota = monthlyQuota;
    }

    public int monthlyQuota() {
        return monthlyQuota;
    }

    public int dailyQuota() {
        return monthlyQuota;
    }
}
