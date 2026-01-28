package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.faritespinoza.tarea.hexagonal.application.port.input.UserUseCase;
import com.faritespinoza.tarea.hexagonal.domain.model.Role;
import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto.UserRequest;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto.UserResponse;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.mapper.UserRestMapper;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.security.SpringSecurity;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.security.AuthFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@Import(SpringSecurity.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserUseCase userUseCase;

    @MockBean
    private UserRestMapper userRestMapper;

    @MockBean
    private AuthFilter authFilter;

    private User buildUser() {
        return User.builder()
                .id(1L)
                .name("Farit")
                .apellidoPaterno("Espinoza")
                .apellidoMaterno("Tuesta")
                .edad(30)
                .dni("12345678")
                .numeroTelefonico("999999999")
                .email("admin@example.com")
                .role(Role.ADMIN)
                .build();
    }

    private UserResponse buildUserResponse() {
        UserResponse r = new UserResponse();
        r.setId(1L);
        r.setName("Farit");
        r.setApellidoPaterno("Espinoza");
        r.setApellidoMaterno("Tuesta");
        r.setEdad(30);
        r.setDni("12345678");
        r.setNumeroTelefonico("999999999");
        r.setEmail("admin@example.com");
        r.setRole(Role.ADMIN);
        return r;
    }

    private UserRequest buildUserRequest() {
        return new UserRequest(
                "Farit",
                "Espinoza",
                "Tuesta",
                "12345678",
                30,
                "999999999",
                "admin@example.com",
                "plain-password",
                Role.USER
        );
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateUser_ReturnsCreated() throws Exception {
        UserRequest request = buildUserRequest();
        User domainUser = buildUser();
        UserResponse response = buildUserResponse();

        when(userRestMapper.toDomain(any(UserRequest.class))).thenReturn(domainUser);
        when(userUseCase.createUser(domainUser)).thenReturn(domainUser);
        when(userRestMapper.toResponse(domainUser)).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("admin@example.com"))
                .andExpect(jsonPath("$.dni").value("12345678"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testFindByDni_AsAdmin_ReturnsOk() throws Exception {
        User user = buildUser();
        UserResponse response = buildUserResponse();

        when(userUseCase.findByDni("12345678")).thenReturn(Optional.of(user));
        when(userRestMapper.toResponse(user)).thenReturn(response);

        mockMvc.perform(get("/api/users/search/dni/{dni}", "12345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dni").value("12345678"));
    }

    @Test
    @WithMockUser(roles = "MONITOR")
    void testFindByDni_AsMonitor_Forbidden() throws Exception {
        mockMvc.perform(get("/api/users/search/dni/{dni}", "12345678"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testFindByApellidoPaterno_AsAdmin_ReturnsOk() throws Exception {
        User user = buildUser();
        UserResponse response = buildUserResponse();

        when(userUseCase.findByApellidoPaterno("Espinoza")).thenReturn(List.of(user));
        when(userRestMapper.toResponse(user)).thenReturn(response);

        mockMvc.perform(get("/api/users/search/apellido-paterno/{apellidoPaterno}", "Espinoza"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].apellidoPaterno").value("Espinoza"));
    }

    @Test
    @WithMockUser(roles = "MONITOR")
    void testFindByApellidoPaterno_AsMonitor_Forbidden() throws Exception {
        mockMvc.perform(get("/api/users/search/apellido-paterno/{apellidoPaterno}", "Espinoza"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MONITOR")
    void testFindUsersYoungerThan_AsMonitor_ReturnsOk() throws Exception {
        User user = buildUser();
        user.setEdad(20);

        UserResponse response = buildUserResponse();
        response.setEdad(20);

        when(userUseCase.findUsersYoungerThan(30)).thenReturn(List.of(user));
        when(userRestMapper.toResponse(user)).thenReturn(response);

        mockMvc.perform(get("/api/users/search/younger-than/{age}", 30))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].edad").value(20));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testFindUsersYoungerThan_AsAdmin_Forbidden() throws Exception {
        mockMvc.perform(get("/api/users/search/younger-than/{age}", 30))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetUserById_AsUser_ReturnsOk() throws Exception {
        User user = buildUser();
        UserResponse response = buildUserResponse();

        when(userUseCase.findUserById(1L)).thenReturn(Optional.of(user));
        when(userRestMapper.toResponse(user)).thenReturn(response);

        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetUserById_NotFound_Returns404() throws Exception {
        when(userUseCase.findUserById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/users/{id}", 99L))
                .andExpect(status().isNotFound());
    }
}