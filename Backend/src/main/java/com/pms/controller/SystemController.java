package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.dto.LoginDTO;
import com.pms.entity.SysRole;
import com.pms.entity.SysUser;
import com.pms.entity.SysUserRole;
import com.pms.service.SysRoleService;
import com.pms.service.SysUserRoleService;
import com.pms.service.SysUserService;
import com.pms.utils.JwtUtils;
import com.pms.vo.LoginVO;
import com.pms.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/system")
public class SystemController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysUserRoleService sysUserRoleService;

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    private List<String> getUserRoles(Integer userId) {
        List<SysUserRole> userRoles = sysUserRoleService.list(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId));
        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> roleIds = userRoles.stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());
        List<SysRole> roles = sysRoleService.listByIds(roleIds);
        return roles.stream()
                .map(SysRole::getCode)
                .collect(Collectors.toList());
    }

    @PostMapping("/login")
    public Result login(@RequestBody LoginDTO loginDTO) {
        System.out.println("后端接收登录请求: " + loginDTO.getUsername() + ", " + loginDTO.getPassword());
        SysUser user = sysUserService.getUserByUsername(loginDTO.getUsername());
        System.out.println("查询到的用户: " + user);
        System.out.print(user);
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword()) 
            && !loginDTO.getPassword().equals(user.getPassword())) {
            return Result.error("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            return Result.error("账号已禁用，请联系管理员");
        }

        String roles = String.join(",", getUserRoles(user.getId()));
        String token = jwtUtils.generateToken(user.getUsername(), user.getId(), roles);
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setExpireTime(jwtUtils.getExpireTime());

        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        userVO.setUsername(user.getUsername());
        userVO.setRoles(getUserRoles(user.getId()));
        loginVO.setUserInfo(userVO);

        return Result.success(loginVO);
    }

    @GetMapping("/info")
    public Result getUserInfo(@RequestHeader("Authorization") String token) {
        String username = jwtUtils.getUsernameFromToken(token.replace("Bearer ", ""));
        SysUser user = sysUserService.getUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        userVO.setRoles(getUserRoles(user.getId()));

        return Result.success(userVO);
    }

    @GetMapping("/role/list")
    @RequiresRoles("admin")
    public Result<List<SysRole>> roleList() {
        return Result.success(sysRoleService.list());
    }

    @GetMapping("/user/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<SysUser>> list(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) String keyword) {
        IPage<SysUser> pageInfo = sysUserService.page(new Page<>(page, size),
                new LambdaQueryWrapper<SysUser>()
                        .like(keyword != null, SysUser::getName, keyword)
                        .or()
                        .like(keyword != null, SysUser::getUsername, keyword));

        return Result.success(new PageResult<SysUser>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @PostMapping("/user")
    @RequiresRoles("admin")
    public Result add(@RequestBody SysUser sysUser) {
        sysUser.setPassword(passwordEncoder.encode("123456"));
        sysUserService.save(sysUser);
        return Result.success(sysUser);
    }

    @PutMapping("/user")
    @RequiresRoles("admin")
    public Result update(@RequestBody SysUser sysUser) {
        sysUserService.updateById(sysUser);
        return Result.success();
    }

    @DeleteMapping("/user/{id}")
    @RequiresRoles("admin")
    public Result delete(@PathVariable Integer id) {
        sysUserService.removeById(id);
        return Result.success();
    }

    @GetMapping("/user/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(sysUserService.getById(id));
    }

    @PostMapping("/user/resetPassword/{id}")
    @RequiresRoles("admin")
    public Result resetPassword(@PathVariable Integer id) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(passwordEncoder.encode("123456"));
        sysUserService.updateById(user);
        return Result.success();
    }

    @PostMapping("/user/changePassword")
    public Result changePassword(@RequestHeader("Authorization") String token,
                                  @RequestParam String oldPassword,
                                  @RequestParam String newPassword) {
        String username = jwtUtils.getUsernameFromToken(token.replace("Bearer ", ""));
        SysUser user = sysUserService.getUserByUsername(username);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserService.updateById(user);
        return Result.success();
    }
}
