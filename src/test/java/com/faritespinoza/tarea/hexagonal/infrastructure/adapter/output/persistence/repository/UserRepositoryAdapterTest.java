package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.repository;

import com.faritespinoza.tarea.hexagonal.domain.model.Role;
import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.entity.UserEntity;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.mapper.UserMapperImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({UserRepositoryAdapter.class, UserMapperImpl.class})
class UserRepositoryAdapterTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepositoryAdapter userRepositoryAdapter;

    @Test
    void testSave_Success() {
        User userToSave = User.builder()
                .name("Jane")
                .apellidoPaterno("Doe")
                .email("jane.doe@example.com")
                .password("password")
                .dni("87654321")
                .role(Role.USER) // Asignar un rol
                .build();

        User savedUser = userRepositoryAdapter.save(userToSave);

        assertNotNull(savedUser.getId());
        UserEntity foundEntity = entityManager.find(UserEntity.class, savedUser.getId());
        assertNotNull(foundEntity);
        assertEquals("jane.doe@example.com", foundEntity.getEmail());
        assertEquals("USER", foundEntity.getRoleName());
    }

    @Test
    void testFindByEmail_Success() {
        UserEntity userEntity = new UserEntity();
        userEntity.setEmail("findme@example.com");
        userEntity.setPassword("password");
        userEntity.setDni("11223344");
        userEntity.setName("Find");
        userEntity.setApellidoPaterno("Me");
        userEntity.setRoleName("USER"); // Asignar un rol
        entityManager.persistAndFlush(userEntity);

        Optional<User> foundUser = userRepositoryAdapter.findByEmail("findme@example.com");

        assertTrue(foundUser.isPresent());
        assertEquals("findme@example.com", foundUser.get().getEmail());
    }

    @Test
    void testFindByEmail_NotFound() {
        Optional<User> foundUser = userRepositoryAdapter.findByEmail("nonexistent@example.com");

        assertFalse(foundUser.isPresent());
    }

    @Test
    void testFindByDni_Success() {
        UserEntity userEntity = new UserEntity();
        userEntity.setDni("44332211");
        userEntity.setEmail("findbydni@example.com");
        userEntity.setPassword("password");
        userEntity.setName("Dni");
        userEntity.setApellidoPaterno("User");
        userEntity.setRoleName("ADMIN"); // Asignar un rol
        entityManager.persistAndFlush(userEntity);

        Optional<User> foundUser = userRepositoryAdapter.findByDni("44332211");

        assertTrue(foundUser.isPresent());
        assertEquals("44332211", foundUser.get().getDni());
    }
}
