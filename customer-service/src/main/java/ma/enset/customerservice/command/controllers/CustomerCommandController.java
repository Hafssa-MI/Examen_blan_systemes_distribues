package ma.enset.customerservice.command.controllers;

import ma.enset.commonapi.commands.customer.CreateCustomerCommand;
import ma.enset.commonapi.commands.customer.UpdateCustomerCommand;
import ma.enset.commonapi.dtos.customer.CustomerRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/customers/commands")
public class CustomerCommandController {

    private final CommandGateway commandGateway;

    public CustomerCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createCustomer(@RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new CreateCustomerCommand(
                UUID.randomUUID().toString(),
                request.getName(), request.getAddress(),
                request.getEmail(), request.getPhone()));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<String> updateCustomer(@PathVariable String id,
                                                    @RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(
                id, request.getName(), request.getAddress(),
                request.getEmail(), request.getPhone()));
    }
}