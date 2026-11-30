package ma.enset.commonapi.events.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.events.BaseEvent;

@Getter
@NoArgsConstructor
public class CategoryCreatedEvent extends BaseEvent {
    private String name;
    private String description;

    public CategoryCreatedEvent(String id, String name, String description) {
        super(id);
        this.name = name;
        this.description = description;
    }
}