package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.repository;

import com.faritespinoza.tarea.hexagonal.application.port.output.UserOutputPort;
import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.entity.UserEntity;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Slf4j
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserOutputPort {

    private final UserJpaRepository jpaRepository;
    private final UserMapper userMapper;

    @Override
    public User save(User user) {
        UserEntity userEntity = this.userMapper.toEntity(user);
        UserEntity entityCreated = this.jpaRepository.save(userEntity);

        log.info("User saved with DNI: {}", user.getDni());
        return this.userMapper.toDomain(entityCreated);
    }

    @Override
    public Optional<User> findById(Long id) {
        return this.jpaRepository.findById(id).map(this.userMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return this.jpaRepository.findByEmail(email).map(this.userMapper::toDomain);
    }

    @Override
    public Optional<User> findByDni(String dni) {
        return this.jpaRepository.findByDni(dni).map(this.userMapper::toDomain);
    }

    @Override
    public List<User> findByApellidoPaterno(String apellidoPaterno) {
        return this.jpaRepository.findByApellidoPaterno(apellidoPaterno).stream()
                .map(this.userMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findUsersYoungerThan(Integer age) {
        return this.jpaRepository.findByEdadLessThan(age).stream()
                .map(this.userMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long count() {
        return this.jpaRepository.count();
    }
}