package apiserver.entity;

import java.math.BigDecimal;

import jakarta.persistence.ConstraintMode;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "store_order")
public class Order {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  // @Column
  private Long orderId;
  @ManyToOne
  @JoinColumn(name = "user_id", foreignKey = @ForeignKey(value = ConstraintMode.NO_CONSTRAINT))
  private User user;
  @ManyToOne
  @JoinColumn(name = "product_id", foreignKey = @ForeignKey(value = ConstraintMode.NO_CONSTRAINT))
  private Product product;
  // @Column
  private BigDecimal orderAmount;
}
