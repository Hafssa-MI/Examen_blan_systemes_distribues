package ma.enset.commonapi.commands.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.BaseCommand;
import ma.enset.commonapi.dtos.order.OrderLineDTO;

import java.time.LocalDate;
import java.util.List;

@Getter
@NoArgsConstructor
public class CreateOrderCommand extends BaseCommand {
    private String customerId;
    private String deliveryAddress;
    private LocalDate deliveryDate;
    private List<OrderLineDTO> lines;

    public CreateOrderCommand(String id, String customerId, String deliveryAddress,
                              LocalDate deliveryDate, List<OrderLineDTO> lines) {
        super(id);
        this.customerId = customerId;
        this.deliveryAddress = deliveryAddress;
        this.deliveryDate = deliveryDate;
        this.lines = lines;
    }
}