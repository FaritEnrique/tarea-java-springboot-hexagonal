package com.faritespinoza.tarea.hexagonal.application.port.output;

import com.faritespinoza.tarea.hexagonal.domain.model.User;
import java.util.List;
import java.util.Optional;

public interface UserOutputPort {

    User save(User user);
    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);

    Optional<User> findByDni(String dni);
    List<User> findByApellidoPaterno(String apellidoPaterno);
    List<User> findUsersYoungerThan(Integer age);

    long count();
}