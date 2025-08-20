package com.famliy.family.api.members;

import com.famliy.family.api.common.dto.MemberDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Member", description = "Member Management API")
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    @Operation(summary = "Create a new member", description = "Creates a new member with the provided details")
    @ApiResponse(responseCode = "201", description = "Member created successfully", 
                 content = @Content(mediaType = "application/json", schema = @Schema(implementation = MemberDTO.class)))
    public ResponseEntity<MemberDTO> createMember(@Valid @RequestBody MemberDTO memberDTO) {
        log.info("REST request to create member: {}", memberDTO.getEmail());
        MemberDTO createdMember = memberService.createMember(memberDTO);
        return new ResponseEntity<>(createdMember, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get member by ID", description = "Retrieves a member by their unique identifier")
    @ApiResponse(responseCode = "200", description = "Member retrieved successfully", 
                 content = @Content(mediaType = "application/json", schema = @Schema(implementation = MemberDTO.class)))
    @ApiResponse(responseCode = "404", description = "Member not found")
    public ResponseEntity<MemberDTO> getMemberById(@PathVariable UUID id) {
        log.info("REST request to get member by ID: {}", id);
        MemberDTO member = memberService.getMemberById(id);
        return ResponseEntity.ok(member);
    }

    @GetMapping
    @Operation(summary = "Get all members", description = "Retrieves all members with pagination and sorting")
    @ApiResponse(responseCode = "200", description = "Members retrieved successfully", 
                 content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class)))
    public ResponseEntity<Page<MemberDTO>> getAllMembers(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {
        
        log.info("REST request to get all members with pagination - page: {}, size: {}", page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<MemberDTO> members = memberService.getAllMembers(pageable);
        return ResponseEntity.ok(members);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update member", description = "Updates an existing member with the provided details")
    @ApiResponse(responseCode = "200", description = "Member updated successfully", 
                 content = @Content(mediaType = "application/json", schema = @Schema(implementation = MemberDTO.class)))
    @ApiResponse(responseCode = "404", description = "Member not found")
    public ResponseEntity<MemberDTO> updateMember(@PathVariable UUID id, @Valid @RequestBody MemberDTO memberDTO) {
        log.info("REST request to update member with ID: {}", id);
        MemberDTO updatedMember = memberService.updateMember(id, memberDTO);
        return ResponseEntity.ok(updatedMember);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete member", description = "Deletes a member by their unique identifier")
    @ApiResponse(responseCode = "204", description = "Member deleted successfully")
    @ApiResponse(responseCode = "404", description = "Member not found")
    public ResponseEntity<Void> deleteMember(@PathVariable UUID id) {
        log.info("REST request to delete member with ID: {}", id);
        memberService.deleteMember(id);
        return ResponseEntity.noContent().build();
    }
}