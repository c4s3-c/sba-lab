package com.company.publicapi.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.publicapi.dto.response.ProfileResponse;
import com.company.publicapi.exception.EntityNotFoundException;
import com.company.publicapi.mapper.ProfileMapper;
import com.company.publicapi.repository.UserRepository;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final ProfileMapper profileMapper;

    public ProfileService(UserRepository userRepository,
                          ProfileMapper profileMapper) {
        this.userRepository = userRepository;
        this.profileMapper = profileMapper;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UUID userId) {
        return userRepository.findById(userId)
                .map(profileMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found"));
    }
}