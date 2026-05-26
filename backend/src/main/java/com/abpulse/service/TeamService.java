package com.abpulse.service;

import com.abpulse.exception.ResourceNotFoundException;
import com.abpulse.model.Team;
import com.abpulse.model.TeamMember;
import com.abpulse.repository.TeamRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Business logic for team and member management.
 */
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public Team getTeamById(String id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", id));
    }

    public Team createTeam(Team team) {
        team.setCreatedAt(LocalDateTime.now());
        return teamRepository.save(team);
    }

    public Team updateTeam(String id, Team teamDetails) {
        Team team = getTeamById(id);
        team.setName(teamDetails.getName());
        team.setDepartment(teamDetails.getDepartment());
        team.setDescription(teamDetails.getDescription());
        return teamRepository.save(team);
    }

    public Team addMember(String teamId, TeamMember member) {
        Team team = getTeamById(teamId);
        member.setId(UUID.randomUUID().toString());
        team.getMembers().add(member);
        return teamRepository.save(team);
    }

    public Team removeMember(String teamId, String memberId) {
        Team team = getTeamById(teamId);
        team.getMembers().removeIf(m -> m.getId().equals(memberId));
        return teamRepository.save(team);
    }

    public void deleteTeam(String id) {
        Team team = getTeamById(id);
        teamRepository.delete(team);
    }
}
