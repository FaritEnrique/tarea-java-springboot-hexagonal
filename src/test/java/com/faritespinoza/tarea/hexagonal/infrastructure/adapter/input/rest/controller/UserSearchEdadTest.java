package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.controller;

import com.faritespinoza.tarea.hexagonal.application.port.input.UserUseCase;
import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.mapper.UserRestMapper;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.security.SpringSecurity;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.security.AuthFilter;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(SpringSecurity.class)
class UserSearchEdadTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserUseCase userUseCase;

    @MockBean
    private UserRestMapper userRestMapper;

    @MockBean
    private AuthFilter authFilter;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    @WithMockUser(roles = "MONITOR")
    void buscarPorEdad_monitor_OK() throws Exception {
        when(userUseCase.findUsersYoungerThan(30))
                .thenReturn(List.of(new User()));

        // Ruta corregida: /api/users/search/younger-than/...
        mockMvc.perform(get("/api/users/search/younger-than/30"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void buscarPorEdad_admin_FORBIDDEN() throws Exception {
        mockMvc.perform(get("/api/users/search/younger-than/30"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void buscarPorEdad_user_FORBIDDEN() throws Exception {
        mockMvc.perform(get("/api/users/search/younger-than/30"))
                .andExpect(status().isForbidden());
    }
}