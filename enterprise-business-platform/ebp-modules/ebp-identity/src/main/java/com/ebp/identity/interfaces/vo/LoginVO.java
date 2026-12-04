package com.ebp.identity.interfaces.vo;

import java.util.List;

public record LoginVO(String accessToken, String refreshToken, String userId, String displayName,
                      String tenantId, List<String> permissions, List<String> roles) {
}
