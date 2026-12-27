package dev.sos0chek.module.utility;

import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;

public class ShulkerPreviewModule extends Module {
    public ShulkerPreviewModule() {
        super("ShulkerPreview", "Preview shulker box contents on hover", Category.UTILITY);
        setEnabled(true);
    }
}
