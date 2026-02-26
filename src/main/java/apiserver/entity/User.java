package apiserver.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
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

  @OneToMany(fetch = FetchType.EAGER, cascade = { CascadeType.REMOVE })
  @JoinColumn(name = "user_id",foreignKey = @ForeignKey(value = ConstraintMode.NO_CONSTRAINT))
  private List<Order> orders;
}
