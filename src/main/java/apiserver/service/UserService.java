package apiserver.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import apiserver.dto.UserCreateDTO;
import apiserver.dto.UserDTO;
import apiserver.entity.User;
import apiserver.exception.ResourceNotFoundException;
import apiserver.repo.OrderRepository;
import apiserver.repo.UserRepository;

@Service
@Transactional
public class UserService {

  private final UserRepository userRepository;
  private final OrderRepository orderRepository;

  public UserService(UserRepository userRepository, OrderRepository orderRepository) {
    this.userRepository = userRepository;
    this.orderRepository = orderRepository;
  }

  public void deleteUser(Long userId) {
    userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    orderRepository.deleteByUser_UserId(userId);
    userRepository.deleteById(userId);
  }

  public List<UserDTO> getAllUsers() {
    return userRepository.findAll().stream()
        .map(this::mapToUserDTO)
        .collect(Collectors.toList());
  }

  public UserDTO getUserById(Long userId) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    return mapToUserDTO(user);
  }

  public UserDTO createUser(UserCreateDTO dto) {
    User user = new User();
    user.setUsername(dto.getUsername());
    User saved = userRepository.save(user);
    return mapToUserDTO(saved);
  }

  public UserDTO updateUser(Long userId, UserCreateDTO dto) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    user.setUsername(dto.getUsername());
    User saved = userRepository.save(user);
    return mapToUserDTO(saved);
  }

  private UserDTO mapToUserDTO(User user) {
    UserDTO dto = new UserDTO();
    dto.setUserId(user.getUserId());
    dto.setUsername(user.getUsername());
    return dto;
  }
}
