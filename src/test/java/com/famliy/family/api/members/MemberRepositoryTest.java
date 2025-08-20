package com.famliy.family.api.members;

import com.famliy.family.api.TestcontainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestcontainersConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
    "spring.flyway.enabled=false"
})
class MemberRepositoryTest {

    @Autowired
    private MemberRepository memberRepository;

    @Test
    void shouldSaveAndFindMember() {
        // Given
        Member member = Member.builder()
                .fullName("John Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .build();

        // When
        Member savedMember = memberRepository.save(member);
        Optional<Member> foundMember = memberRepository.findById(savedMember.getId());

        // Then
        assertThat(foundMember).isPresent();
        assertThat(foundMember.get().getFullName()).isEqualTo("John Doe");
        assertThat(foundMember.get().getEmail()).isEqualTo("john.doe@example.com");
        assertThat(foundMember.get().getPhone()).isEqualTo("1234567890");
    }

    @Test
    void shouldFindByEmail() {
        // Given
        Member member = Member.builder()
                .fullName("Jane Smith")
                .email("jane.smith@example.com")
                .phone("0987654321")
                .build();
        memberRepository.save(member);

        // When
        Optional<Member> foundMember = memberRepository.findByEmail("jane.smith@example.com");

        // Then
        assertThat(foundMember).isPresent();
        assertThat(foundMember.get().getEmail()).isEqualTo("jane.smith@example.com");
    }

    @Test
    void shouldCheckIfEmailExists() {
        // Given
        Member member = Member.builder()
                .fullName("Bob Johnson")
                .email("bob.johnson@example.com")
                .phone("1122334455")
                .build();
        memberRepository.save(member);

        // When
        boolean exists = memberRepository.existsByEmail("bob.johnson@example.com");
        boolean notExists = memberRepository.existsByEmail("nonexistent@example.com");

        // Then
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }
}