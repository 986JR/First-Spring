package com.famliy.family.api.members;

import com.famliy.family.api.common.dto.MemberDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;

    @Override
    @Transactional
    public MemberDTO createMember(MemberDTO memberDTO) {
        log.info("Creating member with email: {}", memberDTO.getEmail());
        
        // Check if member with email or phone already exists
        if (memberRepository.existsByEmail(memberDTO.getEmail())) {
            throw new IllegalArgumentException("Member with email " + memberDTO.getEmail() + " already exists");
        }
        
        if (memberRepository.existsByPhone(memberDTO.getPhone())) {
            throw new IllegalArgumentException("Member with phone " + memberDTO.getPhone() + " already exists");
        }
        
        Member member = Member.builder()
                .fullName(memberDTO.getFullName())
                .email(memberDTO.getEmail())
                .phone(memberDTO.getPhone())
                .build();
                
        Member savedMember = memberRepository.save(member);
        log.info("Member created with ID: {}", savedMember.getId());
        
        return mapToDTO(savedMember);
    }

    @Override
    @Transactional(readOnly = true)
    public MemberDTO getMemberById(UUID id) {
        log.info("Fetching member with ID: {}", id);
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Member not found with ID: " + id));
        return mapToDTO(member);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MemberDTO> getAllMembers(Pageable pageable) {
        log.info("Fetching all members with pagination");
        return memberRepository.findAll(pageable).map(this::mapToDTO);
    }

    @Override
    @Transactional
    public MemberDTO updateMember(UUID id, MemberDTO memberDTO) {
        log.info("Updating member with ID: {}", id);
        
        Member existingMember = memberRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Member not found with ID: " + id));
        
        // Check if email or phone is being changed and if new values already exist
        if (!existingMember.getEmail().equals(memberDTO.getEmail()) && 
            memberRepository.existsByEmail(memberDTO.getEmail())) {
            throw new IllegalArgumentException("Member with email " + memberDTO.getEmail() + " already exists");
        }
        
        if (!existingMember.getPhone().equals(memberDTO.getPhone()) && 
            memberRepository.existsByPhone(memberDTO.getPhone())) {
            throw new IllegalArgumentException("Member with phone " + memberDTO.getPhone() + " already exists");
        }
        
        existingMember.setFullName(memberDTO.getFullName());
        existingMember.setEmail(memberDTO.getEmail());
        existingMember.setPhone(memberDTO.getPhone());
        
        Member updatedMember = memberRepository.save(existingMember);
        log.info("Member updated with ID: {}", updatedMember.getId());
        
        return mapToDTO(updatedMember);
    }

    @Override
    @Transactional
    public void deleteMember(UUID id) {
        log.info("Deleting member with ID: {}", id);
        if (!memberRepository.existsById(id)) {
            throw new EntityNotFoundException("Member not found with ID: " + id);
        }
        memberRepository.deleteById(id);
        log.info("Member deleted with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return memberRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByPhone(String phone) {
        return memberRepository.existsByPhone(phone);
    }

    private MemberDTO mapToDTO(Member member) {
        return MemberDTO.builder()
                .id(member.getId())
                .fullName(member.getFullName())
                .email(member.getEmail())
                .phone(member.getPhone())
                .createdAt(member.getCreatedAt())
                .updatedAt(member.getUpdatedAt())
                .version(member.getVersion())
                .build();
    }
}