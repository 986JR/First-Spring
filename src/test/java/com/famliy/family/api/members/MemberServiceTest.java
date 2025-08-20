package com.famliy.family.api.members;

import com.famliy.family.api.common.dto.MemberDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberServiceImpl memberService;

    @Test
    void shouldCreateMember() {
        // Given
        MemberDTO memberDTO = MemberDTO.builder()
                .fullName("John Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .build();

        Member member = Member.builder()
                .id(UUID.randomUUID())
                .fullName("John Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .build();

        when(memberRepository.existsByEmail(memberDTO.getEmail())).thenReturn(false);
        when(memberRepository.existsByPhone(memberDTO.getPhone())).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenReturn(member);

        // When
        MemberDTO result = memberService.createMember(memberDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
        verify(memberRepository).save(any(Member.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        // Given
        MemberDTO memberDTO = MemberDTO.builder()
                .fullName("John Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .build();

        when(memberRepository.existsByEmail(memberDTO.getEmail())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> memberService.createMember(memberDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Member with email john.doe@example.com already exists");
    }

    @Test
    void shouldGetMemberById() {
        // Given
        UUID memberId = UUID.randomUUID();
        Member member = Member.builder()
                .id(memberId)
                .fullName("John Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .build();

        when(memberRepository.findById(memberId)).thenReturn(Optional.of(member));

        // When
        MemberDTO result = memberService.getMemberById(memberId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(memberId);
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void shouldGetAllMembers() {
        // Given
        Member member1 = Member.builder()
                .id(UUID.randomUUID())
                .fullName("John Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .build();

        Member member2 = Member.builder()
                .id(UUID.randomUUID())
                .fullName("Jane Smith")
                .email("jane.smith@example.com")
                .phone("0987654321")
                .build();

        Pageable pageable = PageRequest.of(0, 10);
        Page<Member> memberPage = new PageImpl<>(List.of(member1, member2));

        when(memberRepository.findAll(pageable)).thenReturn(memberPage);

        // When
        Page<MemberDTO> result = memberService.getAllMembers(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    void shouldUpdateMember() {
        // Given
        UUID memberId = UUID.randomUUID();
        Member existingMember = Member.builder()
                .id(memberId)
                .fullName("John Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .build();

        MemberDTO memberDTO = MemberDTO.builder()
                .fullName("John Smith")
                .email("john.smith@example.com")
                .phone("1234567890")
                .build();

        when(memberRepository.findById(memberId)).thenReturn(Optional.of(existingMember));
        when(memberRepository.existsByEmail(memberDTO.getEmail())).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenReturn(existingMember);

        // When
        MemberDTO result = memberService.updateMember(memberId, memberDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getFullName()).isEqualTo("John Smith");
        verify(memberRepository).save(existingMember);
    }

    @Test
    void shouldDeleteMember() {
        // Given
        UUID memberId = UUID.randomUUID();
        when(memberRepository.existsById(memberId)).thenReturn(true);

        // When
        memberService.deleteMember(memberId);

        // Then
        verify(memberRepository).deleteById(memberId);
    }
}