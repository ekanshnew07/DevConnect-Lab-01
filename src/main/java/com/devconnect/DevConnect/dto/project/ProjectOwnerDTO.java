package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Developer;

/**
 * Bounded owner summary DTO embedded in ProjectResponseDTO to avoid recursive entity graphs.
 */
public class ProjectOwnerDTO {

    private Long id;
    private String name;
    private String email;

    public ProjectOwnerDTO() {}

    public static ProjectOwnerDTO from(Developer developer) {
        if (developer == null) {
            return null;
        }
        ProjectOwnerDTO dto = new ProjectOwnerDTO();
        dto.id = developer.getDeveloperId();
        dto.name = developer.getName();
        dto.email = developer.getEmail();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
