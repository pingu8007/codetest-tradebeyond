package apiserver.controller.v2;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import apiserver.dto.UserCreateDTO;
import apiserver.dto.UserDTO;
import apiserver.service.UserService;

@RestController
@RequestMapping("/api/v2/user")
public class UserV2Controller {

  private final UserService userService;

  public UserV2Controller(UserService userService) {
    this.userService = userService;
  }

  @GetMapping
  public CollectionModel<EntityModel<UserDTO>> getAllUsers() {
    List<EntityModel<UserDTO>> users = userService.getAllUsers().stream()
        .map(dto -> EntityModel.of(dto,
            linkTo(methodOn(UserV2Controller.class).getUserById(dto.getUserId())).withSelfRel(),
            linkTo(methodOn(UserV2Controller.class).getAllUsers()).withRel("users")))
        .collect(Collectors.toList());
    return CollectionModel.of(users,
        linkTo(methodOn(UserV2Controller.class).getAllUsers()).withSelfRel());
  }

  @GetMapping("/{userId}")
  public EntityModel<UserDTO> getUserById(@PathVariable Long userId) {
    UserDTO dto = userService.getUserById(userId);
    return EntityModel.of(dto,
        linkTo(methodOn(UserV2Controller.class).getUserById(userId)).withSelfRel(),
        linkTo(methodOn(UserV2Controller.class).getAllUsers()).withRel("users"));
  }

  @PostMapping
  public ResponseEntity<EntityModel<UserDTO>> createUser(@RequestBody UserCreateDTO dto) {
    UserDTO created = userService.createUser(dto);
    EntityModel<UserDTO> model = EntityModel.of(created,
        linkTo(methodOn(UserV2Controller.class).getUserById(created.getUserId())).withSelfRel(),
        linkTo(methodOn(UserV2Controller.class).getAllUsers()).withRel("users"));
    URI location = linkTo(methodOn(UserV2Controller.class).getUserById(created.getUserId())).toUri();
    return ResponseEntity.created(location).body(model);
  }

  @PutMapping("/{userId}")
  public EntityModel<UserDTO> updateUser(@PathVariable Long userId, @RequestBody UserCreateDTO dto) {
    UserDTO updated = userService.updateUser(userId, dto);
    return EntityModel.of(updated,
        linkTo(methodOn(UserV2Controller.class).getUserById(userId)).withSelfRel(),
        linkTo(methodOn(UserV2Controller.class).getAllUsers()).withRel("users"));
  }

  @DeleteMapping("/{userId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteUser(@PathVariable Long userId) {
    userService.deleteUser(userId);
  }
}
