package com.pms.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserVO {
    private Integer id;
    private String username;
    private String name;
    private String avatar;
    private String phone;
    private String email;
    private Integer deptId;
    private String deptName;
    private Integer status;
    private List<String> roles;
    private List<String> permissions;
    private String token;
}
