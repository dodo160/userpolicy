package com.userpolicy.user.mapper;

import com.userpolicy.user.dto.UserDTO;
import com.userpolicy.user.model.User;
import com.userpolicy.utils.TestUtils;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class UserMapperTest {

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    private static void assertDtoMatchesUser(final User user, final UserDTO userDTO) {
        assertNotNull(userDTO);
        assertEquals(user.getName(), userDTO.getName());
        assertEquals(user.getFirstName(), userDTO.getFirstName());
        assertEquals(user.getLastName(), userDTO.getLastName());
        assertEquals(user.getEmailAddress(), userDTO.getEmailAddress());
        assertEquals(user.getBirthDate(), userDTO.getBirthDate());
        assertEquals(user.getRegisteredOn(), userDTO.getRegisteredOn());
        assertEquals(user.getOrganizationUnit(), userDTO.getOrganizationUnit());
        assertEquals(user.getPolicy(), userDTO.getPolicy());
    }

    private static void assertUserMatchesDto(final UserDTO userDTO, final User user) {
        assertNotNull(user);
        assertEquals(userDTO.getName(), user.getName());
        assertEquals(userDTO.getFirstName(), user.getFirstName());
        assertEquals(userDTO.getLastName(), user.getLastName());
        assertEquals(userDTO.getEmailAddress(), user.getEmailAddress());
        assertEquals(userDTO.getBirthDate(), user.getBirthDate());
        assertEquals(userDTO.getRegisteredOn(), user.getRegisteredOn());
        assertEquals(userDTO.getOrganizationUnit(), user.getOrganizationUnit());
        assertNotNull(user.getPolicy());
    }

    @Test
    public void toDtoTest(){
        final User user = TestUtils.buildUser();

        final UserDTO userDTO = userMapper.toDto(user);

        assertDtoMatchesUser(user, userDTO);
    }

    @Test
    public void toDtoListTest(){
        final User firstUser = TestUtils.buildUser();
        final User secondUser = TestUtils.buildUser();
        secondUser.setName("adoe");

        final List<UserDTO> userDTOs = userMapper.toDtoList(List.of(firstUser, secondUser));

        assertNotNull(userDTOs);
        assertEquals(2, userDTOs.size());
        assertDtoMatchesUser(firstUser, userDTOs.get(0));
        assertDtoMatchesUser(secondUser, userDTOs.get(1));
    }

    @Test
    public void fromDtoListTest(){
        final UserDTO firstUserDTO = TestUtils.buildUserDTO();
        final UserDTO secondUserDTO = TestUtils.buildUserDTO();
        secondUserDTO.setName("adoe");

        final List<User> users = userMapper.fromDtoList(List.of(firstUserDTO, secondUserDTO));

        assertNotNull(users);
        assertEquals(2, users.size());
        assertUserMatchesDto(firstUserDTO, users.get(0));
        assertUserMatchesDto(secondUserDTO, users.get(1));
    }

    @Test
    public void fromDtoTest(){
        final UserDTO userDTO = TestUtils.buildUserDTO();

        final User user = userMapper.fromDto(userDTO);

        assertUserMatchesDto(userDTO, user);
    }
}
