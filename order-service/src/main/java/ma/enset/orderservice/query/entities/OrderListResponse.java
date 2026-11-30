package ma.enset.orderservice.query.entities;

import lombok.*;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class OrderListResponse {
    private List<Order> orders;
}