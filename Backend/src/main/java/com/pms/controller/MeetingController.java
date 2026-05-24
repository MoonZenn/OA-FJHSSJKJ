package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pms.common.Result;
import com.pms.entity.Meeting;
import com.pms.entity.ProjectMember;
import com.pms.entity.SysUser;
import com.pms.mapper.ProjectMemberMapper;
import com.pms.mapper.SysUserMapper;
import com.pms.service.MeetingService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/meeting")
@CrossOrigin
public class MeetingController {

    @Resource
    private MeetingService meetingService;
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private ProjectMemberMapper projectMemberMapper;

    @GetMapping("/page")
    public Result<IPage<com.pms.vo.MeetingVO>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        String role = getRole();
        Integer userId = getUserId();
        String userName = getUserName();
        IPage<com.pms.vo.MeetingVO> result = meetingService.pageWithFilter(page, size, status, role, userName, userId);
        return Result.success(result);
    }

    private String getUserName() {
        Integer userId = getUserId();
        if (userId == null) return null;
        SysUser user = sysUserMapper.selectById(userId);
        return user != null ? user.getName() : null;
    }

    @GetMapping("/month-active")
    public Result<IPage<com.pms.vo.MeetingVO>> monthActive(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Integer userId = getUserId();
        IPage<com.pms.vo.MeetingVO> result = meetingService.getMonthActiveMeetings(page, size, userId);
        return Result.success(result);
    }

    @PutMapping("/{id}/toggle-complete")
    public Result toggleComplete(@PathVariable Integer id) {
        Integer userId = getUserId();
        meetingService.toggleComplete(id, userId);
        return Result.success();
    }

    @GetMapping("/month-stats")
    public Result<Map<String, Object>> monthStats() {
        Map<String, Object> stats = meetingService.getMonthStats();
        return Result.success(stats);
    }

    @GetMapping("/completed")
    public Result<IPage<com.pms.vo.MeetingVO>> completed(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Integer userId = getUserId();
        IPage<com.pms.vo.MeetingVO> result = meetingService.getCompletedMeetings(page, size, userId);
        return Result.success(result);
    }

    @GetMapping("/dept-users")
    public Result<List<SysUser>> deptUsers() {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeptId, 1)
               .eq(SysUser::getStatus, 1)
               .select(SysUser::getId, SysUser::getName, SysUser::getUsername);
        List<SysUser> users = sysUserMapper.selectList(wrapper);
        return Result.success(users);
    }

    @GetMapping("/project-members")
    public Result<List<SysUser>> projectMembers(@RequestParam Integer projectId) {
        LambdaQueryWrapper<ProjectMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(ProjectMember::getProjectId, projectId)
                     .select(ProjectMember::getUserId);
        List<ProjectMember> members = projectMemberMapper.selectList(memberWrapper);

        if (members.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        List<Integer> userIds = members.stream()
                .map(ProjectMember::getUserId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.in(SysUser::getId, userIds)
                   .eq(SysUser::getStatus, 1)
                   .select(SysUser::getId, SysUser::getName, SysUser::getUsername);
        List<SysUser> users = sysUserMapper.selectList(userWrapper);
        return Result.success(users);
    }

    @GetMapping("/{id}")
    public Result<Meeting> getById(@PathVariable Integer id) {
        Meeting meeting = meetingService.getById(id);
        return Result.success(meeting);
    }

    @PostMapping
    public Result add(@RequestBody Meeting meeting) {
        Integer userId = getUserId();
        meetingService.add(meeting, userId);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody Meeting meeting) {
        meetingService.update(meeting);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        meetingService.delete(id);
        return Result.success();
    }

    private Integer getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Object credentials = authentication.getCredentials();
            if (credentials instanceof Integer) {
                return (Integer) credentials;
            }
        }
        return null;
    }

    private String getUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Object principal = authentication.getPrincipal();
            if (principal != null) {
                return principal.toString();
            }
        }
        return null;
    }

    private String getRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
            if (authorities != null && !authorities.isEmpty()) {
                for (GrantedAuthority authority : authorities) {
                    String role = authority.getAuthority();
                    if (role.startsWith("ROLE_")) {
                        return role.substring(5);
                    }
                    return role;
                }
            }
        }
        return "staff";
    }
}
