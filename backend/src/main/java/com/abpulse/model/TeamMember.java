package com.abpulse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Embedded document representing a member within a Team.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamMember {

    private String id;
    private String name;
    private String role;
    private String email;
    private String avatarUrl;
}
