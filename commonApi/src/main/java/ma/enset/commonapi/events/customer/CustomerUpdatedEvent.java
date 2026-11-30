package ma.enset.commonapi.events.customer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.events.BaseEvent;

@Getter
@NoArgsConstructor
public class CustomerUpdatedEvent extends BaseEvent {
    private String name;
    private String address;
    private String email;
    private String phone;

    public CustomerUpdatedEvent(String id, String name, String address, String email, String phone) {
        super(id);
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }
}