package com.famliy.family.api.members;

import com.famliy.family.api.common.dto.MemberDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface MemberService {
    MemberDTO createMember(MemberDTO memberDTO);
    MemberDTO getMemberById(UUID id);
    Page<MemberDTO> getAllMembers(Pageable pageable);
    MemberDTO updateMember(UUID id, MemberDTO memberDTO);
    void deleteMember(UUID id);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
}