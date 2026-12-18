package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperSummaryDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        return developerRepository.getDeveloperBySkill(skill.trim())
                .stream()
                .map(DeveloperSummaryDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        String email = request.getEmail().trim();
        String phone = request.getPhoneNumber().trim();

        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Developer already exists with email: " + email);
        }
        if (developerRepository.existsByPhoneNumber(phone)) {
            throw new DuplicateResourceException("Developer already exists with phoneNumber: " + phone);
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(request.getName().trim());
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phone);
        newDeveloper.setBio(request.getBio().trim());
        newDeveloper.setYearsOfExperience(request.getYearsOfExperience());
        newDeveloper.setGitHubURL(normalizeOptionalUrl(request.getGithubUrl()));
        newDeveloper.setLinkedInURL(normalizeOptionalUrl(request.getLinkedInUrl()));
        newDeveloper.setSkills(skillResolver.resolveSkills(request.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer existing = findDeveloperOrThrow(developerId);

        String email = request.getEmail().trim();
        String phone = request.getPhoneNumber().trim();
        validateUniqueEmailAndPhone(email, phone, developerId);

        existing.setName(request.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phone);
        existing.setBio(request.getBio().trim());
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setGitHubURL(normalizeOptionalUrl(request.getGithubUrl()));
        existing.setLinkedInURL(normalizeOptionalUrl(request.getLinkedInUrl()));
        existing.setSkills(skillResolver.resolveSkills(request.getSkills()));
        existing.setUpdatedAt(LocalDateTime.now());

        Developer savedDeveloper = developerRepository.save(existing);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (request.getName() != null) {
            existing.setName(requireNonBlank(request.getName(), "name"));
        }
        if (request.getEmail() != null) {
            String email = requireNonBlank(request.getEmail(), "email");
            if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
                throw new DuplicateResourceException("Developer already exists with email: " + email);
            }
            existing.setEmail(email);
        }
        if (request.getPhoneNumber() != null) {
            String phone = requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new DuplicateResourceException("Developer already exists with phoneNumber: " + phone);
            }
            existing.setPhoneNumber(phone);
        }
        if (request.getBio() != null) {
            existing.setBio(requireNonBlank(request.getBio(), "bio"));
        }
        if (request.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getGithubUrl() != null) {
            existing.setGitHubURL(normalizeOptionalUrl(request.getGithubUrl()));
        }
        if (request.getLinkedInUrl() != null) {
            existing.setLinkedInURL(normalizeOptionalUrl(request.getLinkedInUrl()));
        }
        if (request.getSkills() != null) {
            existing.setSkills(skillResolver.resolveSkills(request.getSkills()));
        }

        existing.setUpdatedAt(LocalDateTime.now());
        Developer savedDeveloper = developerRepository.save(existing);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void validateUniqueEmailAndPhone(String email, String phone, Long excludeDeveloperId) {
        if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, excludeDeveloperId)) {
            throw new DuplicateResourceException("Developer already exists with email: " + email);
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, excludeDeveloperId)) {
            throw new DuplicateResourceException("Developer already exists with phoneNumber: " + phone);
        }
    }

    private String requireNonBlank(String value, String fieldName) {
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new BadRequestException("Field '" + fieldName + "' must not be blank");
        }
        return trimmed;
    }

    private String normalizeOptionalUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        return url.trim();
    }
}
