package com.juwaicambodia.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.dto.request.branch.BranchRequest;
import com.juwaicambodia.dto.response.branch.BranchResponse;
import com.juwaicambodia.entity.Branch;
import com.juwaicambodia.entity.Province;
import com.juwaicambodia.entity.User;
import com.juwaicambodia.enums.Role;
import com.juwaicambodia.exception.BadRequestException;
import com.juwaicambodia.exception.ResourceNotFoundException;
import com.juwaicambodia.repository.BranchRepository;
import com.juwaicambodia.repository.ProvinceRepository;
import com.juwaicambodia.repository.UserRepository;
import com.juwaicambodia.service.BranchService;
import com.juwaicambodia.util.SecurityUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BranchServiceImpl implements BranchService {
    private final BranchRepository branchRepository;
    private final ProvinceRepository provinceRepository;
    private final UserRepository userRepository;

    @Override @Transactional
    public BranchResponse create(BranchRequest request) {
        if (branchRepository.findByCodeIgnoreCase(request.getCode().trim()).isPresent()) {
            throw new BadRequestException("A branch with this code already exists.");
        }
        Branch branch = new Branch();
        apply(branch, request);
        return toResponse(branchRepository.save(branch));
    }

    @Override @Transactional
    public BranchResponse update(Long branchId, BranchRequest request) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch", "id", branchId));
        branchRepository.findByCodeIgnoreCase(request.getCode().trim())
                .filter(other -> !other.getId().equals(branchId))
                .ifPresent(other -> { throw new BadRequestException("A branch with this code already exists."); });
        apply(branch, request);
        return toResponse(branchRepository.save(branch));
    }

    @Override public List<BranchResponse> getAll() {
        return branchRepository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Override public BranchResponse getMyManagedBranch() {
        if (SecurityUtils.getCurrentRole() != Role.BRANCH_MANAGER) {
            throw new BadRequestException("Only a Branch Manager has a managed branch.");
        }
        return toResponse(currentUser().getManagedBranch());
    }

    private void apply(Branch branch, BranchRequest request) {
        Province province = request.getProvinceId() == null ? null : provinceRepository.findById(request.getProvinceId())
                .orElseThrow(() -> new ResourceNotFoundException("Province", "id", request.getProvinceId()));
        branch.setName(request.getName().trim());
        branch.setCode(request.getCode().trim().toUpperCase());
        branch.setProvince(province);
        branch.setDistrict(request.getDistrict());
        branch.setAddress(request.getAddress());
        if (request.getActive() != null) branch.setActive(request.getActive());
    }

    private User currentUser() {
        return userRepository.findById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", SecurityUtils.getCurrentUserId()));
    }

    private BranchResponse toResponse(Branch branch) {
        if (branch == null) throw new BadRequestException("No branch has been assigned to this Branch Manager.");
        return BranchResponse.builder().id(branch.getId()).name(branch.getName()).code(branch.getCode())
                .provinceId(branch.getProvince() == null ? null : branch.getProvince().getId())
                .provinceName(branch.getProvince() == null ? null : branch.getProvince().getName())
                .district(branch.getDistrict()).address(branch.getAddress()).active(branch.isActive()).build();
    }
}
