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

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class)
@Import(SpringSecurity.class)
class UserSearchDniTest {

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
    @WithMockUser(roles = "ADMIN")
    void buscarPorDni_admin_OK() throws Exception {
        // Corregido: findByDni devuelve Optional<User>
        when(userUseCase.findByDni("12345678"))
                .thenReturn(Optional.of(new User()));

        // Ruta corregida: /api/users/search/dni/...
        mockMvc.perform(get("/api/users/search/dni/12345678"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void buscarPorDni_user_Forbidden() throws Exception {
        mockMvc.perform(get("/api/users/search/dni/12345678"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MONITOR")
    void buscarPorDni_monitor_Forbidden() throws Exception {
        mockMvc.perform(get("/api/users/search/dni/12345678"))
                .andExpect(status().isForbidden());
    }
}