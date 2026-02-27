package apiserver.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import apiserver.exception.ResourceNotFoundException;
import apiserver.repo.UserRepository;

@Service
@Transactional
public class UserService {

  private final UserRepository userRepository;

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public void deleteUser(Long userId) {
    userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    userRepository.deleteById(userId);
  }
}
