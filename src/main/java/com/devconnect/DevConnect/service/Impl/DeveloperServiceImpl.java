package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill)
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this email or phone already exists");
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(request.getName());
        newDeveloper.setEmail(request.getEmail());
        newDeveloper.setPhoneNumber(request.getPhoneNumber());
        newDeveloper.setBio(request.getBio());
        newDeveloper.setLinkedInURL(request.getLinkedInUrl());
        newDeveloper.setGitHubURL(request.getGithubUrl());
        newDeveloper.setYearsOfExperience(request.getYearsOfExperience());
        newDeveloper.setSkills(ServiceValidationHelper.resolveSkills(skillRepository, request.getSkillIds()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        String name = ServiceValidationHelper.requireNonBlank(request.getName(), "name");
        String email = ServiceValidationHelper.requireNonBlank(request.getEmail(), "email");
        String phoneNumber = ServiceValidationHelper.requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        String bio = ServiceValidationHelper.requireNonBlank(request.getBio(), "bio");

        checkContactConflict(email, phoneNumber, developerId);

        existing.setName(name);
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(bio);
        existing.setGitHubURL(request.getGithubUrl());
        existing.setLinkedInURL(request.getLinkedInUrl());
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(ServiceValidationHelper.resolveSkills(skillRepository, request.getSkillIds()));

        Developer savedDeveloper = developerRepository.save(existing);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        if (request.getName() != null) {
            existing.setName(ServiceValidationHelper.requireNonBlank(request.getName(), "name"));
        }
        if (request.getEmail() != null) {
            String email = ServiceValidationHelper.requireNonBlank(request.getEmail(), "email");
            if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
            }
            existing.setEmail(email);
        }
        if (request.getPhoneNumber() != null) {
            String phone = ServiceValidationHelper.requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already in use");
            }
            existing.setPhoneNumber(phone);
        }
        if (request.getBio() != null) {
            existing.setBio(ServiceValidationHelper.requireNonBlank(request.getBio(), "bio"));
        }
        if (request.getGithubUrl() != null) {
            existing.setGitHubURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            existing.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkillIds() != null) {
            existing.setSkills(ServiceValidationHelper.resolveSkills(skillRepository, request.getSkillIds()));
        }

        Developer savedDeveloper = developerRepository.save(existing);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    private void checkContactConflict(String email, String phoneNumber, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)
                || developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this email or phone already exists");
        }
    }
}
