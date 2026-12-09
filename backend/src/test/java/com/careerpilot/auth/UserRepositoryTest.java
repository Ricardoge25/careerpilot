package com.careerpilot.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.careerpilot.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesUserAndGeneratesIdAndCreationDate() {
        User saved = userRepository.saveAndFlush(new User("ana@example.com", "fake-hash"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void findsUserByEmailStoredInLowercase() {
        userRepository.saveAndFlush(new User("  Ana@Example.COM ", "fake-hash"));

        assertThat(userRepository.findByEmail("ana@example.com"))
            .isPresent()
            .get()
            .extracting(User::getEmail)
            .isEqualTo("ana@example.com");
    }

    @Test
    void rejectsDuplicatedEmail() {
        userRepository.saveAndFlush(new User("ana@example.com", "fake-hash"));

        User duplicate = new User("ANA@example.com", "other-hash");

        assertThatThrownBy(() -> userRepository.saveAndFlush(duplicate))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

}
