package dev.sos0chek.module.utility;

import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;

public class ItemCooldownsModule extends Module {
    public ItemCooldownsModule() {
        super("ItemCooldowns", "Highlight items on cooldown in inventory slots", Category.UTILITY);
        setEnabled(true);
    }
}
