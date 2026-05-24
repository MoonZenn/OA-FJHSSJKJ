package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.entity.Meeting;
import com.pms.entity.Project;
import com.pms.entity.SysUser;
import com.pms.mapper.MeetingMapper;
import com.pms.mapper.ProjectMapper;
import com.pms.mapper.SysUserMapper;
import com.pms.service.MeetingService;
import com.pms.vo.MeetingVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MeetingServiceImpl implements MeetingService {

    @Resource
    private MeetingMapper meetingMapper;
    @Resource
    private ProjectMapper projectMapper;
    @Resource
    private SysUserMapper sysUserMapper;

    @Override
    public IPage<MeetingVO> page(Integer page, Integer size, Integer userId, String role, Integer deptId) {
        Page<Meeting> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Meeting> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Meeting::getMeetingTime);

        IPage<Meeting> result = meetingMapper.selectPage(pageInfo, wrapper);
        return convertToVO(result, userId);
    }

    @Override
    public IPage<MeetingVO> pageWithFilter(Integer page, Integer size, String status, String role, String userName, Integer userId) {
        Page<Meeting> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Meeting> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Meeting::getStatus, status);
        }
        wrapper.orderByDesc(Meeting::getMeetingTime);

        boolean isHighRole = "admin".equals(role) || "departmentmanager".equals(role);
        if (isHighRole) {
            IPage<Meeting> result = meetingMapper.selectPage(pageInfo, wrapper);
            return convertToVO(result, userId);
        }

        LambdaQueryWrapper<Meeting> userWrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            userWrapper.eq(Meeting::getStatus, status);
        }
        
        userWrapper.and(w -> {
            w.eq(Meeting::getCreateBy, userId);
            if (userName != null && !userName.isEmpty()) {
                w.or().like(Meeting::getParticipants, userName)
                 .or().like(Meeting::getParticipants, "；" + userName)
                 .or().like(Meeting::getParticipants, userName + "；")
                 .or().eq(Meeting::getParticipants, userName);
            }
        });
        
        userWrapper.orderByDesc(Meeting::getMeetingTime);
        IPage<Meeting> result = meetingMapper.selectPage(pageInfo, userWrapper);
        return convertToVO(result, userId);
    }

    @Override
    public IPage<MeetingVO> getMonthActiveMeetings(Integer page, Integer size, Integer userId) {
        Page<Meeting> pageInfo = new Page<>(page, size);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthStart = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LambdaQueryWrapper<Meeting> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Meeting::getMeetingTime, monthStart)
               .ne(Meeting::getStatus, "已完成")
               .orderByDesc(Meeting::getMeetingTime);
        IPage<Meeting> result = meetingMapper.selectPage(pageInfo, wrapper);
        return convertToVO(result, userId);
    }

    @Override
    public Map<String, Object> getMonthStats() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthStart = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime monthEnd = now.plusMonths(1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        LambdaQueryWrapper<Meeting> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.ge(Meeting::getMeetingTime, monthStart)
                    .lt(Meeting::getMeetingTime, monthEnd);
        long total = meetingMapper.selectCount(totalWrapper);

        LambdaQueryWrapper<Meeting> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.ge(Meeting::getMeetingTime, monthStart)
                        .lt(Meeting::getMeetingTime, monthEnd)
                        .eq(Meeting::getStatus, "已完成");
        long completed = meetingMapper.selectCount(completedWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("completed", completed);
        return result;
    }

    @Override
    public void toggleComplete(Integer meetingId, Integer userId) {
        Meeting meeting = meetingMapper.selectById(meetingId);
        if (meeting == null) return;

        List<Integer> completedUserIds = meeting.getCompletedUserIds();
        if (completedUserIds == null) {
            completedUserIds = new ArrayList<>();
        }

        if (completedUserIds.contains(userId)) {
            completedUserIds.remove(userId);
        } else {
            completedUserIds.add(userId);
        }

        meeting.setCompletedUserIds(completedUserIds);
        meetingMapper.updateById(meeting);
    }

    @Override
    public IPage<MeetingVO> getCompletedMeetings(Integer page, Integer size, Integer userId) {
        Page<Meeting> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<Meeting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Meeting::getStatus, "已完成")
               .orderByDesc(Meeting::getMeetingTime);

        IPage<Meeting> result = meetingMapper.selectPage(pageInfo, wrapper);
        return convertToVO(result, userId);
    }

    @Override
    public Meeting getById(Integer id) {
        return meetingMapper.selectById(id);
    }

    @Override
    public void add(Meeting meeting, Integer userId) {
        meeting.setCreateBy(userId);
        meeting.setCreateTime(LocalDateTime.now());
        meeting.setStatus("待召开");
        
        if (userId != null) {
            SysUser user = sysUserMapper.selectById(userId);
            if (user != null && user.getName() != null) {
                String participants = meeting.getParticipants();
                if (participants == null || participants.isEmpty()) {
                    meeting.setParticipants(user.getName());
                } else if (!participants.contains(user.getName())) {
                    meeting.setParticipants(participants + "；" + user.getName());
                }
            }
        }
        
        meetingMapper.insert(meeting);
    }

    @Override
    public void update(Meeting meeting) {
        meetingMapper.updateById(meeting);
    }

    @Override
    public void delete(Integer id) {
        meetingMapper.deleteById(id);
    }

    private IPage<MeetingVO> convertToVO(IPage<Meeting> page, Integer currentUserId) {
        List<Meeting> records = page.getRecords();
        List<MeetingVO> voList = records.stream().map(m -> {
            MeetingVO vo = new MeetingVO();
            BeanUtils.copyProperties(m, vo);

            if (m.getProjectId() != null) {
                Project project = projectMapper.selectById(m.getProjectId());
                if (project != null) {
                    vo.setProjectName(project.getName());
                }
            }

            if (m.getHostId() != null) {
                SysUser host = sysUserMapper.selectById(m.getHostId());
                if (host != null) {
                    vo.setHostName(host.getName());
                }
            }

            if (m.getCreateBy() != null) {
                SysUser creator = sysUserMapper.selectById(m.getCreateBy());
                if (creator != null) {
                    vo.setCreatorName(creator.getName());
                }
            }

            String status = m.getStatus();
            String statusClass = "info";
            if ("已完成".equals(status)) {
                statusClass = "success";
            } else if ("进行中".equals(status)) {
                statusClass = "primary";
            } else if ("待召开".equals(status)) {
                statusClass = "warning";
            }
            vo.setStatusClass(statusClass);

            if (currentUserId != null && m.getCompletedUserIds() != null) {
                vo.setCompleted(m.getCompletedUserIds().contains(currentUserId));
            } else {
                vo.setCompleted(false);
            }

            return vo;
        }).collect(Collectors.toList());

        Page<MeetingVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }
}
