package ma.enset.orderservice.command.controllers;

import ma.enset.commonapi.commands.order.ChangeOrderStatusCommand;
import ma.enset.commonapi.commands.order.CreateOrderCommand;
import ma.enset.commonapi.dtos.order.OrderRequestDTO;
import ma.enset.commonapi.enums.OrderStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/order/commands")
public class OrderCommandController {

    private final CommandGateway commandGateway;

    public OrderCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<String> create(@RequestBody OrderRequestDTO request) {
        if (request.getLines() != null) {
            request.getLines().forEach(l -> l.setId(UUID.randomUUID().toString()));
        }
        return commandGateway.send(new CreateOrderCommand(
                UUID.randomUUID().toString(), request.getCustomerId(),
                request.getDeliveryAddress(), request.getDeliveryDate(),
                request.getLines()));
    }

    @PutMapping("/{id}/status")
    public CompletableFuture<String> changeStatus(@PathVariable String id,
                                                  @RequestParam OrderStatus status) {
        return commandGateway.send(new ChangeOrderStatusCommand(id, status));
    }
}