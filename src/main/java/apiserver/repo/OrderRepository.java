package apiserver.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import apiserver.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
  List<Order> findByUser_UserId(Long userId);
  void deleteByUser_UserId(Long userId);
}
