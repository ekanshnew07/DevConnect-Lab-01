package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Compact summary DTO for Project list and search responses.
 */
public class ProjectSummaryDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private List<String> techStack;
    private Long ownerId;
    private String ownerName;
    private int memberCount;
    private String githubUrl;
    private LocalDateTime createdAt;

    public ProjectSummaryDTO() {}

    public static ProjectSummaryDTO from(Project project) {
        ProjectSummaryDTO dto = new ProjectSummaryDTO();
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
        if (project.getOwner() != null) {
            dto.ownerId = project.getOwner().getDeveloperId();
            dto.ownerName = project.getOwner().getName();
        }
        dto.memberCount = project.getMembers() != null ? project.getMembers().size() : 0;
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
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
