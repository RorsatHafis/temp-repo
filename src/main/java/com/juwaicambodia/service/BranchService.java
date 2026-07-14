package com.juwaicambodia.service;

import java.util.List;

import com.juwaicambodia.dto.request.branch.BranchRequest;
import com.juwaicambodia.dto.response.branch.BranchResponse;

public interface BranchService {
    BranchResponse create(BranchRequest request);
    BranchResponse update(Long branchId, BranchRequest request);
    List<BranchResponse> getAll();
    BranchResponse getMyManagedBranch();
}
