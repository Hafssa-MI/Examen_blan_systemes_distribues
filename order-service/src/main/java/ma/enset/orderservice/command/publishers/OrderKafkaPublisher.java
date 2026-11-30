package ma.enset.orderservice.command.publishers;

import ma.enset.commonapi.events.order.OrderCreatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@ProcessingGroup("kafka-publisher")
public class OrderKafkaPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public OrderKafkaPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        BigDecimal total = event.getLines().stream()
                .map(l -> l.getUnitPrice()
                        .multiply(BigDecimal.valueOf(l.getQuantity()))
                        .multiply(BigDecimal.ONE.subtract(
                                l.getDiscount() == null ? BigDecimal.ZERO : l.getDiscount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        kafkaTemplate.send("orders-topic", "orders", total.toPlainString());
    }
}