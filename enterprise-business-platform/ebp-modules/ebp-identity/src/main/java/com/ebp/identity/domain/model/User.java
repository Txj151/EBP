package com.ebp.identity.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User {

    private Long id;
    private Long tenantId;
    private String username;
    private String passwordHash;
    private String displayName;
    private String mobile;
    private String email;
    private Integer status;
    private LocalDateTime lastLoginAt;
    private List<String> roleCodes = new ArrayList<>();
    private List<String> roleNames = new ArrayList<>();

    public boolean isEnabled() {
        return status != null && status == 1;
    }
}
