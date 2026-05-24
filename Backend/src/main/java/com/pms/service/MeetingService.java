package com.pms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pms.entity.Meeting;
import com.pms.vo.MeetingVO;

public interface MeetingService {
    IPage<MeetingVO> page(Integer page, Integer size, Integer userId, String role, Integer deptId);
    IPage<MeetingVO> pageWithFilter(Integer page, Integer size, String status, String role, String userName, Integer userId);
    IPage<MeetingVO> getMonthActiveMeetings(Integer page, Integer size, Integer userId);
    IPage<MeetingVO> getCompletedMeetings(Integer page, Integer size, Integer userId);
    java.util.Map<String, Object> getMonthStats();
    void toggleComplete(Integer meetingId, Integer userId);
    Meeting getById(Integer id);
    void add(Meeting meeting, Integer userId);
    void update(Meeting meeting);
    void delete(Integer id);
}
