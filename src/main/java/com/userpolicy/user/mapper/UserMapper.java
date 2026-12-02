package com.userpolicy.user.mapper;

import com.userpolicy.user.dto.UserDTO;
import com.userpolicy.user.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper()
public interface UserMapper {

    UserDTO toDto(User entity);

    @Mapping(target = "policy", ignore = true)
    User fromDto(UserDTO dto);

    List<UserDTO> toDtoList(List<User> list);

    List<User> fromDtoList(List<UserDTO> list);
}
