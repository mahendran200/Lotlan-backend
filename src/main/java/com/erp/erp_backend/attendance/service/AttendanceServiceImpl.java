package com.erp.erp_backend.attendance.service;

import com.erp.erp_backend.attendance.dto.AttendanceResponse;
import com.erp.erp_backend.attendance.entity.Attendance;
import com.erp.erp_backend.attendance.repository.AttendanceRepository;
import com.erp.erp_backend.common.enums.AttendanceStatus;
import com.erp.erp_backend.common.exception.BadRequestException;
import com.erp.erp_backend.common.exception.ResourceNotFoundException;
import com.erp.erp_backend.user.entity.User;
import com.erp.erp_backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository, UserRepository userRepository) {
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public AttendanceResponse checkIn(Long userId) {
        if (attendanceRepository.findByUserIdAndDate(userId, LocalDate.now()).isPresent()) {
            throw new BadRequestException("Already checked in today");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Attendance attendance = Attendance.builder()
                .user(user)
                .date(LocalDate.now())
                .status(AttendanceStatus.PRESENT)
                .checkInTime(LocalDateTime.now())
                .build();

        return toResponse(attendanceRepository.save(attendance));
    }

    @Override
    @Transactional
    public AttendanceResponse checkOut(Long userId) {
        Attendance attendance = attendanceRepository.findByUserIdAndDate(userId, LocalDate.now())
                .orElseThrow(() -> new BadRequestException("You have not checked in today"));
        attendance.setCheckOutTime(LocalDateTime.now());
        return toResponse(attendanceRepository.save(attendance));
    }

    @Override
    public List<AttendanceResponse> getMyAttendance(Long userId) {
        return attendanceRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private AttendanceResponse toResponse(Attendance a) {
        return AttendanceResponse.builder()
                .id(a.getId())
                .userId(a.getUser().getId())
                .userName(a.getUser().getFullName())
                .date(a.getDate())
                .status(a.getStatus())
                .checkInTime(a.getCheckInTime())
                .checkOutTime(a.getCheckOutTime())
                .build();
    }
}
