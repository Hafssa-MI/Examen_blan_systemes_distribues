package ma.enset.commonapi.dtos.order;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderLineDTO {
    private String id;
    private String productId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal discount;
}