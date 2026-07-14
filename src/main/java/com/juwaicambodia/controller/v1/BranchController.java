package com.juwaicambodia.controller.v1;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.juwaicambodia.dto.request.branch.BranchRequest;
import com.juwaicambodia.dto.response.branch.BranchResponse;
import com.juwaicambodia.dto.response.common.ApiResponse;
import com.juwaicambodia.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/v1/branches") 
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @GetMapping 
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getAll() { 
        return ResponseEntity.ok(ApiResponse.ok(branchService.getAll())); 
    }

    @GetMapping("/me") 
    @PreAuthorize("hasRole('BRANCH_MANAGER')")
    public ResponseEntity<ApiResponse<BranchResponse>> getMine() { 
        return ResponseEntity.ok(ApiResponse.ok(branchService.getMyManagedBranch())); 
    }
    @PostMapping 
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BranchResponse>> create(@Valid @RequestBody BranchRequest request) { 

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.created("Branch created.", branchService.create(request))
        ); 

    }
    @PutMapping("/{id}") 
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BranchResponse>> update(
        @PathVariable Long id, 
        @Valid @RequestBody BranchRequest request) { 

        return ResponseEntity.ok(ApiResponse.ok(branchService.update(id, request), "Branch updated.")); 

    }
    
}
