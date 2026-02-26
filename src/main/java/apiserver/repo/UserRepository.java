package apiserver.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import apiserver.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

}
