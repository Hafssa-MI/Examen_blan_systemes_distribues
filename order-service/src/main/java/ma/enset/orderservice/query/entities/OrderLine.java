package ma.enset.orderservice.query.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Getter @Setter @NoArgsConstructor
public class OrderLine {
    @Id
    private String id;
    private String productId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal discount;
    @ManyToOne
    @JsonIgnore
    private Order order;
}