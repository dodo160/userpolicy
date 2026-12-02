package com.userpolicy.user.api;

import com.userpolicy.common.exception.NotFoundException;
import com.userpolicy.user.dto.UserDTO;
import com.userpolicy.user.mapper.UserMapperImpl;
import com.userpolicy.user.model.User;
import com.userpolicy.user.service.UserService;
import com.userpolicy.utils.TestUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserRestController.class)
@Import(UserMapperImpl.class)
class UserRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void getByIdTest() throws Exception {
        final User user = TestUtils.buildUser();
        final UserDTO userDTO = TestUtils.buildUserDTO();

        when(userService.findById("jdoe")).thenReturn(user);

        mockMvc.perform(get("/user/{id}", "jdoe")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(userDTO)));
    }

    @Test
    void getByIdNotFoundTest() throws Exception {
        when(userService.findById("missing")).thenReturn(null);

        mockMvc.perform(get("/user/{id}", "missing")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void getAllUsersTest() throws Exception {
        final List<User> users = List.of(TestUtils.buildUser());
        final List<UserDTO> usersDTO = List.of(TestUtils.buildUserDTO());
        when(userService.findAll()).thenReturn(users);

        mockMvc.perform(get("/user")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(usersDTO)));
    }

    @Test
    void getAllUsersEmptyTest() throws Exception {
        final List<User> users = Collections.EMPTY_LIST;
        final List<UserDTO> userDTOS = Collections.EMPTY_LIST;
        when(userService.findAll()).thenReturn(users);

        mockMvc.perform(get("/user")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(userDTOS)));
    }

    @Test
    void addUserTest() throws Exception {
        final User user = TestUtils.buildUser();
        user.setPolicy(new TreeSet<>());
        final User userOut = TestUtils.buildUser();
        final UserDTO userDTO = TestUtils.buildUserDTO();
        userDTO.setPolicy(new TreeSet<>());
        final UserDTO userDTOOut = TestUtils.buildUserDTO();

        when(userService.createOrUpdate(user)).thenReturn(userOut);

        mockMvc.perform(post("/user")
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().json(objectMapper.writeValueAsString(userDTOOut)));
    }

    @Test
    void addUsersTest() throws Exception {
        final User user = TestUtils.buildUser();
        user.setPolicy(new TreeSet<>());
        final User userOut = TestUtils.buildUser();
        final UserDTO userDTO = TestUtils.buildUserDTO();
        userDTO.setPolicy(new TreeSet<>());
        final UserDTO userDTOOut = TestUtils.buildUserDTO();

        when(userService.addUsers(List.of(user))).thenReturn(List.of(userOut));

        mockMvc.perform(post("/user/addusers")
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(List.of(userDTO))))
                .andExpect(status().isCreated())
                .andExpect(content().json(objectMapper.writeValueAsString(List.of(userDTOOut))));
    }

    @Test
    void updateUserTest() throws Exception {
        final User user = TestUtils.buildUser();
        user.setPolicy(new TreeSet<>());
        final User userOut = TestUtils.buildUser();
        final UserDTO userDTO = TestUtils.buildUserDTO();
        userDTO.setPolicy(new TreeSet<>());
        final UserDTO userDTOOut = TestUtils.buildUserDTO();

        when(userService.createOrUpdate(user)).thenReturn(userOut);

        mockMvc.perform(put("/user")
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(userDTOOut)));
    }

    @Test
    void deleteUserTest() throws Exception {
        mockMvc.perform(delete("/user/{id}", "jdoe"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteUserNotFoundTest() throws Exception {
        doThrow(new NotFoundException("User not found")).when(userService).deleteById("missing");
        mockMvc.perform(delete("/user/{id}", "missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }
}
