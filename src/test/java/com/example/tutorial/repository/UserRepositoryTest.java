package com.example.tutorial.repository;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.example.tutorial.model.UserModel;
import com.example.tutorial.model.enums.Role;

@DataJpaTest
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
public class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    public void UserRepositoryTest_Register_Success() {
        UserModel user = UserModel.builder()
                .username("Test")
                .email("Test@test.com")
                .password("password")
                .fullName("TEST")
                .role(Role.USER)
                .build();
        @SuppressWarnings("null")
        UserModel savedUser = userRepository.save(user);
        Assertions.assertThat(savedUser).isNotNull();
        org.junit.jupiter.api.Assertions.assertEquals(user, savedUser);
    }

    @Test
    public void UserRepositoryTest_Login() {
        UserModel user = UserModel.builder()
                .username("Test")
                .email("Test@test.com")
                .password("password")
                .fullName("TEST")
                .role(Role.USER)
                .build();
        @SuppressWarnings("null")
        UserModel savedUser = userRepository.save(user);
        UserModel loggedUser = userRepository.findByUsername("Test").get();
        Assertions.assertThat(loggedUser).isNotNull();
        org.junit.jupiter.api.Assertions.assertEquals(savedUser, loggedUser);
    }

}
