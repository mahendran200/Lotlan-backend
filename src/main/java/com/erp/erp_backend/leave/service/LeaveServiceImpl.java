package com.erp.erp_backend.leave.service;

import com.erp.erp_backend.common.enums.LeaveStatus;
import com.erp.erp_backend.common.enums.NotificationType;
import com.erp.erp_backend.common.enums.RoleType;
import com.erp.erp_backend.common.exception.BadRequestException;
import com.erp.erp_backend.common.exception.ResourceNotFoundException;
import com.erp.erp_backend.common.exception.UnauthorizedException;
import com.erp.erp_backend.leave.dto.LeaveRequestDto;
import com.erp.erp_backend.leave.dto.LeaveResponse;
import com.erp.erp_backend.leave.entity.LeaveRequest;
import com.erp.erp_backend.leave.repository.LeaveRequestRepository;
import com.erp.erp_backend.notification.service.NotificationService;
import com.erp.erp_backend.user.entity.User;
import com.erp.erp_backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Leave approval hierarchy (fixed, not configurable per request):
 *  - EMPLOYEE applies  -> only their direct MANAGER can approve/reject.
 *  - MANAGER applies   -> only the MD can approve/reject.
 *  - MD applies         -> auto-approved (nobody sits above an MD).
 *
 * Every request stores exactly one `approver`. approve()/reject() checks the
 * calling user's id against that stored approver - so even another manager,
 * or the wrong MD in a multi-MD setup, cannot act on someone else's request.
 */
@Service
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public LeaveServiceImpl(LeaveRequestRepository leaveRequestRepository,
                             UserRepository userRepository,
                             NotificationService notificationService) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public LeaveResponse apply(Long userId, LeaveRequestDto request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        User approver = resolveApprover(user);
        boolean autoApproved = (user.getRole() == RoleType.MD);

        LeaveRequest leave = LeaveRequest.builder()
                .user(user)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .reason(request.getReason())
                .status(autoApproved ? LeaveStatus.APPROVED : LeaveStatus.PENDING)
                .approver(approver)
                .build();

        LeaveRequest saved = leaveRequestRepository.save(leave);

        if (autoApproved) {
            // Nobody approves an MD's leave - just let every manager/MD know.
            notifyManagementOfMdLeave(user, saved);
        } else {
            notificationService.notify(
                    approver,
                    "Leave request from " + user.getFullName(),
                    user.getFullName() + " requested leave from " + saved.getStartDate()
                            + " to " + saved.getEndDate() + ".",
                    NotificationType.LEAVE_REQUEST,
                    saved.getId()
            );
        }

        return toResponse(saved);
    }

    @Override
    public List<LeaveResponse> getMyLeaves(Long userId) {
        return leaveRequestRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeaveResponse> getPendingApprovals(Long approverId) {
        return leaveRequestRepository
                .findByApproverIdAndStatusOrderByCreatedAtDesc(approverId, LeaveStatus.PENDING)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public LeaveResponse approve(Long leaveId, Long reviewerId) {
        return updateStatus(leaveId, reviewerId, LeaveStatus.APPROVED);
    }

    @Override
    @Transactional
    public LeaveResponse reject(Long leaveId, Long reviewerId) {
        return updateStatus(leaveId, reviewerId, LeaveStatus.REJECTED);
    }

    /**
     * EMPLOYEE  -> their manager (must exist and must be a MANAGER or the MD).
     * MANAGER   -> the MD (prefers this manager's own `manager` link if it points
     *              to an MD, otherwise falls back to any MD in the system).
     * MD        -> null; caller treats this as auto-approved.
     */
    private User resolveApprover(User applicant) {
        if (applicant.getRole() == RoleType.EMPLOYEE) {
            User manager = applicant.getManager();
            if (manager == null) {
                throw new BadRequestException(
                        "You don't have a manager assigned, so a leave request can't be routed for approval. Ask an MD to set one.");
            }
            return manager;
        }

        if (applicant.getRole() == RoleType.MANAGER) {
            if (applicant.getManager() != null && applicant.getManager().getRole() == RoleType.MD) {
                return applicant.getManager();
            }
            return userRepository.findByRole(RoleType.MD).stream()
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException(
                            "No MD is configured in the system to approve manager leave requests."));
        }

        // MD - no approver needed.
        return null;
    }

    private void notifyManagementOfMdLeave(User md, LeaveRequest saved) {
        userRepository.findByActiveTrue().stream()
                .filter(u -> !u.getId().equals(md.getId()))
                .filter(u -> u.getRole() == RoleType.MD || u.getRole() == RoleType.MANAGER)
                .forEach(u -> notificationService.notify(
                        u,
                        md.getFullName() + " is on leave",
                        md.getFullName() + " will be on leave from " + saved.getStartDate()
                                + " to " + saved.getEndDate() + ".",
                        NotificationType.LEAVE_STATUS_CHANGED,
                        saved.getId()
                ));
    }

    private LeaveResponse updateStatus(Long leaveId, Long reviewerId, LeaveStatus status) {
        LeaveRequest leave = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request", "id", leaveId));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new BadRequestException("This leave request has already been reviewed.");
        }
        if (leave.getApprover() == null) {
            throw new BadRequestException("This leave request does not require approval.");
        }
        if (!leave.getApprover().getId().equals(reviewerId)) {
            throw new UnauthorizedException(
                    "Only " + leave.getApprover().getFullName() + " can review this leave request.");
        }

        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", reviewerId));

        leave.setStatus(status);
        leave.setReviewedBy(reviewer);
        LeaveRequest saved = leaveRequestRepository.save(leave);

        notificationService.notify(
                saved.getUser(),
                "Leave request " + status.name().toLowerCase(),
                reviewer.getFullName() + " " + status.name().toLowerCase() + " your leave request for "
                        + saved.getStartDate() + " to " + saved.getEndDate() + ".",
                NotificationType.LEAVE_STATUS_CHANGED,
                saved.getId()
        );

        return toResponse(saved);
    }

    private LeaveResponse toResponse(LeaveRequest l) {
        return LeaveResponse.builder()
                .id(l.getId())
                .userId(l.getUser().getId())
                .userName(l.getUser().getFullName())
                .startDate(l.getStartDate())
                .endDate(l.getEndDate())
                .reason(l.getReason())
                .status(l.getStatus())
                .approverId(l.getApprover() != null ? l.getApprover().getId() : null)
                .approverName(l.getApprover() != null ? l.getApprover().getFullName() : null)
                .build();
    }
}
