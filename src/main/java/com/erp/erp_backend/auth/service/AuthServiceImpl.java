package com.erp.erp_backend.auth.service;

import com.erp.erp_backend.auth.dto.LoginRequest;
import com.erp.erp_backend.auth.dto.LoginResponse;
import com.erp.erp_backend.auth.dto.RefreshTokenRequest;
import com.erp.erp_backend.auth.dto.RegisterRequest;
import com.erp.erp_backend.auth.entity.RefreshToken;
import com.erp.erp_backend.auth.repository.RefreshTokenRepository;
import com.erp.erp_backend.common.enums.RoleType;
import com.erp.erp_backend.common.exception.BadRequestException;
import com.erp.erp_backend.common.exception.DuplicateResourceException;
import com.erp.erp_backend.common.exception.ResourceNotFoundException;
import com.erp.erp_backend.common.exception.UnauthorizedException;
import com.erp.erp_backend.department.entity.Department;
import com.erp.erp_backend.department.repository.DepartmentRepository;
import com.erp.erp_backend.security.CustomUserDetails;
import com.erp.erp_backend.security.JwtTokenProvider;
import com.erp.erp_backend.user.dto.UserResponse;
import com.erp.erp_backend.user.entity.User;
import com.erp.erp_backend.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                            UserRepository userRepository,
                            DepartmentRepository departmentRepository,
                            RefreshTokenRepository refreshTokenRepository,
                            PasswordEncoder passwordEncoder,
                            JwtTokenProvider jwtTokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = principal.getUser();

        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String refreshToken = jwtTokenProvider.generateRefreshToken(principal);
        saveRefreshToken(user, refreshToken);

        return buildLoginResponse(user, accessToken, refreshToken);
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request, Long createdByUserId) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A user with this email already exists");
        }

        User creator = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", createdByUserId));

        // Enforce the hierarchy: MD creates MANAGERs, MANAGER creates EMPLOYEEs.
        if (creator.getRole() == RoleType.MD && request.getRole() != RoleType.MANAGER) {
            throw new BadRequestException("MD can only create MANAGER accounts");
        }
        if (creator.getRole() == RoleType.MANAGER && request.getRole() != RoleType.EMPLOYEE) {
            throw new BadRequestException("Manager can only create EMPLOYEE accounts");
        }
        if (creator.getRole() == RoleType.EMPLOYEE) {
            throw new BadRequestException("Employees cannot create user accounts");
        }

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));
        }

        User manager = null;
        if (request.getRole() == RoleType.EMPLOYEE) {
            Long managerId = request.getManagerId() != null ? request.getManagerId() : creator.getId();
            manager = userRepository.findById(managerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Manager", "id", managerId));
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .department(department)
                .manager(manager)
                .phoneNumber(request.getPhoneNumber())
                .active(true)
                .build();

        User saved = userRepository.save(user);
        return toUserResponse(saved);
    }

    @Override
    @Transactional
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (storedToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(storedToken);
            throw new UnauthorizedException("Refresh token expired, please login again");
        }

        User user = storedToken.getUser();
        CustomUserDetails principal = new CustomUserDetails(user);

        String newAccessToken = jwtTokenProvider.generateAccessToken(principal);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(principal);

        refreshTokenRepository.delete(storedToken);
        saveRefreshToken(user, newRefreshToken);

        return buildLoginResponse(user, newAccessToken, newRefreshToken);
    }

    @Override
    @Transactional
    public void logout(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    private void saveRefreshToken(User user, String token) {
        RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenExpirationMs / 1000))
                .build();
        refreshTokenRepository.save(refreshToken);
    }

    private LoginResponse buildLoginResponse(User user, String accessToken, String refreshToken) {
        return LoginResponse.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .departmentId(user.getDepartment() != null ? user.getDepartment().getId() : null)
                .departmentName(user.getDepartment() != null ? user.getDepartment().getName() : null)
                .managerId(user.getManager() != null ? user.getManager().getId() : null)
                .managerName(user.getManager() != null ? user.getManager().getFullName() : null)
                .phoneNumber(user.getPhoneNumber())
                .active(user.isActive())
                .build();
    }
}
