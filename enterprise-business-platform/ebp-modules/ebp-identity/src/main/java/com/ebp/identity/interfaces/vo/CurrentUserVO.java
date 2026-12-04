package com.ebp.identity.interfaces.vo;

import java.util.List;

public record CurrentUserVO(String id, String username, String displayName, String tenantId,
                            List<String> permissions, List<String> roles) {
}
