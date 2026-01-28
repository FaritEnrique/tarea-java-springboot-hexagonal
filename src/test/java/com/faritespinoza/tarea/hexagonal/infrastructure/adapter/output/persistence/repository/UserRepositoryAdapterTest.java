package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.repository;

import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.entity.UserEntity;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.mapper.UserMapperImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({UserRepositoryAdapter.class, UserMapperImpl.class})
class UserRepositoryAdapterTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepositoryAdapter userRepositoryAdapter;

    private UserEntity buildUserEntity(String name, String apellidoPaterno, Integer edad, String dni) {
        UserEntity e = new UserEntity();
        e.setName(name);
        e.setApellidoPaterno(apellidoPaterno);
        e.setApellidoMaterno("Test");
        e.setEdad(edad);
        e.setEmail(name.toLowerCase() + "@example.com");
        e.setPassword("password");
        e.setDni(dni);
        e.setNumeroTelefonico("999999999");
        e.setEnabled(true);
        e.setRoleName("USER");
        return e;
    }

    @Test
    void testFindByDni_ReturnsUser() {
        UserEntity userEntity = buildUserEntity("DniUser", "Perez", 30, "44332211");
        entityManager.persistAndFlush(userEntity);

        Optional<User> found = userRepositoryAdapter.findByDni("44332211");

        assertTrue(found.isPresent());
        assertEquals("44332211", found.get().getDni());
        assertEquals("DniUser", found.get().getName());
    }

    @Test
    void testFindByApellidoPaterno_ReturnsMatchingUsers() {
        UserEntity u1 = buildUserEntity("User1", "Espinoza", 25, "11111111");
        UserEntity u2 = buildUserEntity("User2", "Espinoza", 35, "22222222");
        UserEntity u3 = buildUserEntity("User3", "Garcia", 40, "33333333");

        entityManager.persist(u1);
        entityManager.persist(u2);
        entityManager.persist(u3);
        entityManager.flush();

        List<User> found = userRepositoryAdapter.findByApellidoPaterno("Espinoza");

        assertEquals(2, found.size());
        assertTrue(found.stream().allMatch(u -> "Espinoza".equals(u.getApellidoPaterno())));
    }

    @Test
    void testFindUsersYoungerThan_ReturnsOnlyYoungerUsers() {
        UserEntity u1 = buildUserEntity("Young1", "Lopez", 20, "44444444");
        UserEntity u2 = buildUserEntity("Young2", "Lopez", 25, "55555555");
        UserEntity u3 = buildUserEntity("Older",  "Lopez", 40, "66666666");

        entityManager.persist(u1);
        entityManager.persist(u2);
        entityManager.persist(u3);
        entityManager.flush();

        List<User> found = userRepositoryAdapter.findUsersYoungerThan(30);

        assertEquals(2, found.size());
        assertTrue(found.stream().allMatch(u -> u.getEdad() < 30));
    }
}