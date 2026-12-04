package com.ebp.identity.interfaces.vo;

import java.util.List;

public record UserVO(String id, String username, String displayName, String mobile, String email,
                     Integer status, String lastLoginAt, List<String> roleCodes,
                     List<String> roleNames) {
}
