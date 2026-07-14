package com.juwaicambodia.controller.v1;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.juwaicambodia.dto.request.user.UserAdminUpdateRequest;
import com.juwaicambodia.dto.request.user.UserCreateRequest;
import com.juwaicambodia.dto.response.common.ApiResponse;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.user.UserResponse;
import com.juwaicambodia.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/v1/users") 
@RequiredArgsConstructor 
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    @GetMapping 
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAll(
        @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) { 

        return ResponseEntity.ok(ApiResponse.ok(userService.getAll(pageable))); 

    }

    @PostMapping 
    public ResponseEntity<ApiResponse<UserResponse>> create(@Valid @RequestBody UserCreateRequest request) { 

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.created("User created.", userService.create(request))
        ); 

    }

    @PatchMapping("/{id}") public ResponseEntity<ApiResponse<UserResponse>> update(
        @PathVariable Long id, 
        @Valid @RequestBody UserAdminUpdateRequest request) {

            return ResponseEntity.ok(ApiResponse.ok(userService.update(id, request), "User updated.")); 

        }
        
}
