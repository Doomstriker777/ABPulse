package com.abpulse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an engineering team responsible for one or more monitored services.
 * Contains embedded TeamMember documents for team composition.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "teams")
public class Team {

    @Id
    private String id;

    @NotBlank(message = "Team name is required")
    private String name;

    private String department;

    private String description;

    @Builder.Default
    private List<TeamMember> members = new ArrayList<>();

    private int serviceCount;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
