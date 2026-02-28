package apiserver.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "store_user")
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  // @Column
  private Long userId;
  // @Column
  private String username;
}
