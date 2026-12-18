package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Single-object response DTO for Project endpoints (GET /{id}, POST, PUT, PATCH).
 */
public class ProjectResponseDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private List<String> techStack;
    private ProjectOwnerDTO owner;
    private List<ProjectMemberSummaryDTO> members;
    private int memberCount;
    private String githubUrl;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.id = project.getProjectId();
        dto.projectTitle = project.getProjectTitle();
        dto.description = project.getDescription();
        if (project.getTechStack() != null) {
            dto.techStack = project.getTechStack()
                    .stream()
                    .map(Skill::getName)
                    .sorted()
                    .collect(Collectors.toList());
        } else {
            dto.techStack = List.of();
        }
        dto.owner = ProjectOwnerDTO.from(project.getOwner());
        if (project.getMembers() != null) {
            dto.members = project.getMembers()
                    .stream()
                    .map(ProjectMemberSummaryDTO::from)
                    .collect(Collectors.toList());
        } else {
            dto.members = List.of();
        }
        dto.memberCount = dto.members.size();
        dto.githubUrl = project.getGithubUrl();
        dto.createdAt = project.getCreatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public ProjectOwnerDTO getOwner() {
        return owner;
    }

    public void setOwner(ProjectOwnerDTO owner) {
        this.owner = owner;
    }

    public List<ProjectMemberSummaryDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberSummaryDTO> members) {
        this.members = members;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
