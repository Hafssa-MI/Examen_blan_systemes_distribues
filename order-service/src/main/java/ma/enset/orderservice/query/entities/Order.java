package ma.enset.orderservice.query.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.commonapi.enums.OrderStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor
public class Order {
    @Id
    private String id;
    private String customerId;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<OrderLine> lines = new ArrayList<>();
}