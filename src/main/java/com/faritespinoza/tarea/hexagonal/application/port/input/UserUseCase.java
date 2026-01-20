package com.faritespinoza.tarea.hexagonal.application.port.input;

import com.faritespinoza.tarea.hexagonal.domain.model.User;
import java.util.List;
import java.util.Optional;

public interface UserUseCase {

    User createUser(User user);

    Optional<User> findByDni(String dni);
    List<User> findByApellidoPaterno(String apellidoPaterno);
    List<User> findUsersYoungerThan(Integer age);

    Optional<User> findUserById(Long id);
    Optional<User> findByEmail(String email);
}