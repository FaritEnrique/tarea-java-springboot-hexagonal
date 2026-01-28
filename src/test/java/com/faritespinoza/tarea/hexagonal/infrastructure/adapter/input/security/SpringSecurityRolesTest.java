package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.security;

import com.faritespinoza.tarea.hexagonal.application.port.input.UserUseCase;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.controller.UserController;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.mapper.UserRestMapper;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.security.AuthFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class)
@Import(SpringSecurity.class)
class SpringSecurityRolesTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserUseCase userUseCase;

    @MockBean
    private UserRestMapper userRestMapper;

    @MockBean
    private AuthFilter authFilter;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminRole_Matrix() throws Exception {
        mockMvc.perform(get("/api/users/search/dni/{dni}", "12345678"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/users/search/apellido-paterno/{apellidoPaterno}", "Espinoza"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/users/search/younger-than/{age}", 30))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MONITOR")
    void monitorRole_Matrix() throws Exception {
        mockMvc.perform(get("/api/users/search/younger-than/{age}", 30))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/users/search/dni/{dni}", "12345678"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/users/search/apellido-paterno/{apellidoPaterno}", "Espinoza"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void userRole_CannotUseSearchEndpoints() throws Exception {
        mockMvc.perform(get("/api/users/search/dni/{dni}", "12345678"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/users/search/apellido-paterno/{apellidoPaterno}", "Espinoza"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/users/search/younger-than/{age}", 30))
                .andExpect(status().isForbidden());
    }
}