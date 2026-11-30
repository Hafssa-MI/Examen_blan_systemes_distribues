package ma.enset.commonapi.commands.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.BaseCommand;
import ma.enset.commonapi.enums.ProductState;

@Getter
@NoArgsConstructor
public class ChangeProductStateCommand extends BaseCommand {
    private ProductState state;

    public ChangeProductStateCommand(String id, ProductState state) {
        super(id);
        this.state = state;
    }
}