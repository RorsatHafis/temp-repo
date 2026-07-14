package com.juwaicambodia.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.dto.request.user.UserAdminUpdateRequest;
import com.juwaicambodia.dto.request.user.UserCreateRequest;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.user.UserResponse;
import com.juwaicambodia.entity.Branch;
import com.juwaicambodia.entity.User;
import com.juwaicambodia.enums.Role;
import com.juwaicambodia.exception.BadRequestException;
import com.juwaicambodia.exception.ResourceNotFoundException;
import com.juwaicambodia.repository.BranchRepository;
import com.juwaicambodia.repository.UserRepository;
import com.juwaicambodia.service.UserService;
import com.juwaicambodia.util.SecurityUtils;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor @Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;

    @Override @Transactional
    public UserResponse create(UserCreateRequest request) {
        if (request.getRole() == Role.AGENT) throw new BadRequestException("Agents must use the agent registration workflow.");
        if (userRepository.existsByEmail(request.getEmail())) throw new BadRequestException("An account with this email address already exists.");
        User user = new User();
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole()); user.setActive(true);
        user.setManagedBranch(resolveManagerBranch(request.getRole(), request.getManagedBranchId()));
        return toResponse(userRepository.save(user));
    }

    @Override public PageResponse<UserResponse> getAll(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Override @Transactional
    public UserResponse update(Long userId, UserAdminUpdateRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (userId.equals(SecurityUtils.getCurrentUserId()) && Boolean.FALSE.equals(request.getActive()))
            throw new BadRequestException("You cannot suspend your own account.");
        Role role = request.getRole() == null ? user.getRole() : request.getRole();
        if (role == Role.AGENT && user.getRole() != Role.AGENT)
            throw new BadRequestException("Create agent accounts through registration; role conversion to AGENT is not supported.");
        user.setRole(role);
        if (request.getActive() != null) user.setActive(request.getActive());
        if (request.getRole() != null || request.getManagedBranchId() != null || role != Role.BRANCH_MANAGER)
            user.setManagedBranch(resolveManagerBranch(role, request.getManagedBranchId()));
        return toResponse(userRepository.save(user));
    }

    private Branch resolveManagerBranch(Role role, Long branchId) {
        if (role != Role.BRANCH_MANAGER) return null;
        if (branchId == null) throw new BadRequestException("A Branch Manager must be assigned to a branch.");
        Branch branch = branchRepository.findById(branchId).orElseThrow(() -> new ResourceNotFoundException("Branch", "id", branchId));
        if (!branch.isActive()) throw new BadRequestException("A Branch Manager cannot be assigned to an inactive branch.");
        return branch;
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder().id(user.getId()).email(user.getEmail()).role(user.getRole())
                .roleDisplay(user.getRole().getDisplayName()).active(user.isActive())
                .managedBranchId(user.getManagedBranch() == null ? null : user.getManagedBranch().getId())
                .managedBranchName(user.getManagedBranch() == null ? null : user.getManagedBranch().getName())
                .createdAt(user.getCreatedAt()).updatedAt(user.getUpdatedAt()).build();
    }
}
