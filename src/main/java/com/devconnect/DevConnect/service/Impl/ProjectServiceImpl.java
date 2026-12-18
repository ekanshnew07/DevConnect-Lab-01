package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectSummaryDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        return projectRepository.findByTechStackSkillName(skill.trim())
                .stream()
                .map(ProjectSummaryDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findByDeveloperId(developerId)
                .stream()
                .map(ProjectSummaryDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = findDeveloperOrThrow(request.getOwnerId());
        String title = request.getProjectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(title, owner.getDeveloperId())) {
            throw new DuplicateResourceException(
                    "Project already exists with title '" + title + "' for owner id " + owner.getDeveloperId()
            );
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setDescription(request.getDescription().trim());
        project.setOwner(owner);
        project.setGithubUrl(normalizeOptionalUrl(request.getGithubUrl()));
        project.setTechStack(skillResolver.resolveSkills(request.getTechStack()));
        project.setMembers(resolveMembers(project, request.getMembers()));

        Project savedProject = projectRepository.save(project);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project existing = findProjectOrThrow(id);
        Developer owner = findDeveloperOrThrow(request.getOwnerId());
        String title = request.getProjectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, owner.getDeveloperId(), id)) {
            throw new DuplicateResourceException(
                    "Project already exists with title '" + title + "' for owner id " + owner.getDeveloperId()
            );
        }

        existing.setProjectTitle(title);
        existing.setDescription(request.getDescription().trim());
        existing.setOwner(owner);
        existing.setGithubUrl(normalizeOptionalUrl(request.getGithubUrl()));
        existing.setTechStack(skillResolver.resolveSkills(request.getTechStack()));

        // Flush orphan removals before inserting replacement members to satisfy (developer_id, project_id) uniqueness.
        existing.getMembers().clear();
        projectRepository.flush();
        existing.addMembers(resolveMembers(existing, request.getMembers()));

        Project savedProject = projectRepository.save(existing);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project existing = findProjectOrThrow(id);

        Developer effectiveOwner = existing.getOwner();
        if (request.getOwnerId() != null) {
            effectiveOwner = findDeveloperOrThrow(request.getOwnerId());
        }

        String effectiveTitle = existing.getProjectTitle();
        if (request.getProjectTitle() != null) {
            effectiveTitle = requireNonBlank(request.getProjectTitle(), "projectTitle");
        }

        if ((request.getProjectTitle() != null || request.getOwnerId() != null)
                && projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                        effectiveTitle, effectiveOwner.getDeveloperId(), id)) {
            throw new DuplicateResourceException(
                    "Project already exists with title '" + effectiveTitle + "' for owner id "
                            + effectiveOwner.getDeveloperId()
            );
        }

        existing.setProjectTitle(effectiveTitle);
        existing.setOwner(effectiveOwner);

        if (request.getDescription() != null) {
            existing.setDescription(requireNonBlank(request.getDescription(), "description"));
        }
        if (request.getGithubUrl() != null) {
            existing.setGithubUrl(normalizeOptionalUrl(request.getGithubUrl()));
        }
        if (request.getTechStack() != null) {
            existing.setTechStack(skillResolver.resolveSkills(request.getTechStack()));
        }
        if (request.getMembers() != null) {
            existing.getMembers().clear();
            projectRepository.flush();
            existing.addMembers(resolveMembers(existing, request.getMembers()));
        }

        Project savedProject = projectRepository.save(existing);
        return ProjectResponseDTO.from(savedProject);
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private List<ProjectMember> resolveMembers(Project project, List<ProjectMemberRequestDTO> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> seenDeveloperIds = new HashSet<>();
        List<ProjectMember> resolved = new ArrayList<>();
        for (ProjectMemberRequestDTO memberRequest : memberRequests) {
            Long developerId = memberRequest.getDeveloperId();
            if (!seenDeveloperIds.add(developerId)) {
                throw new DuplicateResourceException(
                        "Duplicate member developerId " + developerId + " in project members list"
                );
            }
            Developer memberDev = findDeveloperOrThrow(developerId);
            ProjectMemberRole role = memberRequest.getRole() != null
                    ? memberRequest.getRole()
                    : ProjectMemberRole.CONTRIBUTOR;
            resolved.add(new ProjectMember(memberDev, project, role));
        }
        return resolved;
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
