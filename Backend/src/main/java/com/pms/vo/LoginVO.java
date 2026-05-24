package com.pms.vo;

import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private Long expireTime;
    private UserVO userInfo;
}
