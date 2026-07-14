package com.juwaicambodia.service;

import org.springframework.data.domain.Pageable;
import com.juwaicambodia.dto.request.user.UserAdminUpdateRequest;
import com.juwaicambodia.dto.request.user.UserCreateRequest;
import com.juwaicambodia.dto.response.common.PageResponse;
import com.juwaicambodia.dto.response.user.UserResponse;

public interface UserService {
    UserResponse create(UserCreateRequest request);
    PageResponse<UserResponse> getAll(Pageable pageable);
    UserResponse update(Long userId, UserAdminUpdateRequest request);
}
