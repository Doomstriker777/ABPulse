package com.abpulse.controller;

import com.abpulse.dto.ApiResponse;
import com.abpulse.model.Team;
import com.abpulse.model.TeamMember;
import com.abpulse.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for team and member management.
 */
@RestController
@RequestMapping("/api/v1/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Team>>> getAllTeams() {
        return ResponseEntity.ok(ApiResponse.success(teamService.getAllTeams()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Team>> getTeamById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(teamService.getTeamById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Team>> createTeam(@Valid @RequestBody Team team) {
        Team created = teamService.createTeam(team);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Team>> updateTeam(
            @PathVariable String id, @Valid @RequestBody Team team) {
        return ResponseEntity.ok(ApiResponse.success(teamService.updateTeam(id, team)));
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<ApiResponse<Team>> addMember(
            @PathVariable String id, @RequestBody TeamMember member) {
        return ResponseEntity.ok(ApiResponse.success(teamService.addMember(id, member)));
    }

    @DeleteMapping("/{id}/members/{memberId}")
    public ResponseEntity<ApiResponse<Team>> removeMember(
            @PathVariable String id, @PathVariable String memberId) {
        return ResponseEntity.ok(ApiResponse.success(teamService.removeMember(id, memberId)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTeam(@PathVariable String id) {
        teamService.deleteTeam(id);
        return ResponseEntity.ok(ApiResponse.success("Team deleted", null));
    }
}
