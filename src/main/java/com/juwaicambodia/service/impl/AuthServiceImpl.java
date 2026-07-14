package com.juwaicambodia.service.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.juwaicambodia.dto.request.auth.LoginRequest;
import com.juwaicambodia.dto.request.auth.RegisterRequest;
import com.juwaicambodia.dto.response.auth.AuthResponse;
import com.juwaicambodia.entity.Agent;
import com.juwaicambodia.entity.Province;
import com.juwaicambodia.entity.User;
import com.juwaicambodia.enums.AgentStatus;
import com.juwaicambodia.enums.Role;
import com.juwaicambodia.exception.BadRequestException;
import com.juwaicambodia.exception.ResourceNotFoundException;
import com.juwaicambodia.repository.AgentRepository;
import com.juwaicambodia.repository.ProvinceRepository;
import com.juwaicambodia.repository.UserRepository;
import com.juwaicambodia.security.CustomUserDetails;
import com.juwaicambodia.security.JwtTokenProvider;
import com.juwaicambodia.service.AuthService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AgentRepository agentRepository;
    private final ProvinceRepository provinceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse register (RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {

            throw new BadRequestException(
                    "An account with this email address already exists."
            );

        }

        Province province = null;

        if (request.getProvinceId() != null) {

            province = provinceRepository.findById(request.getProvinceId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Province", "id", request.getProvinceId()));

        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.AGENT);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        Agent agent = new Agent();
        agent.setUser(savedUser);
        agent.setFullName(request.getFullName());
        agent.setPhone(request.getPhone());
        agent.setProvince(province);
        agent.setStatus(AgentStatus.PENDING);

        Agent savedAgent = agentRepository.save(agent);

        log.info("New agent registered: email={}, agentId={}", request.getEmail(), savedAgent.getId());

        String token = jwtTokenProvider.generateToken(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );

        return buildAuthResponse(token, savedUser, savedAgent.getId());

    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login (LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        Long agentId = null;

        if (userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"))
            ) {

            agentId = agentRepository.findByUserId(userDetails.getId())
                    .map(agent -> agent.getId())
                    .orElse(null);

        }
 
        String token = jwtTokenProvider.generateToken(
                userDetails.getId(),
                userDetails.getEmail(),
                userDetails.getAuthorities().iterator().next().getAuthority()
                        .replace("ROLE_", "")
        );
 
        log.debug("User logged in: {}", userDetails.getEmail());

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationMs())
                .email(userDetails.getEmail())
                .role(Role.valueOf(userDetails.getAuthorities().iterator()
                        .next().getAuthority().replace("ROLE_", ""))
                )
                .agentId(agentId)
                .build();

    }

    private AuthResponse buildAuthResponse(String token, User user, Long agentId) {

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationMs())
                .email(user.getEmail())
                .role(user.getRole())
                .agentId(agentId)
                .build();

    }
    
}
