package com.userpolicy.user.api;

import com.userpolicy.common.exception.ErrorResponse;
import com.userpolicy.common.exception.NotFoundException;
import com.userpolicy.user.dto.UserDTO;
import com.userpolicy.user.mapper.UserMapper;
import com.userpolicy.user.model.User;
import com.userpolicy.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/user")
public class UserRestController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserRestController(final UserService userService, final UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @Operation(summary = "Get user by ID", description = "Returns an user by its identifier")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDTO> getById(@PathVariable final String id) {
        final User user = userService.findById(id);
        if (Objects.isNull(user)) {
            throw new NotFoundException("User not found");
        }
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    @Operation(summary = "Get all users", description = "Returns all users")
    @ApiResponse(responseCode = "200", description = "Users found")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userMapper.toDtoList(userService.findAll()));
    }

    @Operation(summary = "Create user", description = "Creates a new user and returns the created user.")
    @ApiResponse(responseCode = "201", description = "User created")
    @ApiResponse(responseCode = "400", description = "Validation failed or request constraints were violated",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDTO> addUser(@Valid @RequestBody final UserDTO userDTO) {
        final UserDTO body = userMapper.toDto(userService.createOrUpdate(userMapper.fromDto(userDTO)));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @Operation(summary = "Create users", description = "Creates a new users and returns the created users.")
    @ApiResponse(responseCode = "201", description = "Users created")
    @ApiResponse(responseCode = "400", description = "Validation failed or request constraints were violated",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(value = "/addusers", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<UserDTO>> addUsers(@RequestBody @NotEmpty final List<@Valid @NotNull UserDTO> userDTOList) {
        final List<UserDTO> result = userMapper.toDtoList(userService.addUsers(userMapper.fromDtoList(userDTOList)));
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @Operation(summary = "Update user by id", description = "Updates an existing user.")
    @ApiResponse(responseCode = "200", description = "User updated")
    @ApiResponse(responseCode = "400", description = "Validation failed or request constraints were violated",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDTO> updateUser(@Valid @RequestBody final UserDTO userDTO) {
        final UserDTO body = userMapper.toDto(userService.createOrUpdate(userMapper.fromDto(userDTO)));
        return ResponseEntity.ok(body);
    }

    @Operation(summary = "Delete user by id", description = "Deletes an exist user.")
    @ApiResponse(responseCode = "204", description = "User deleted")
    @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") final String id) {
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
