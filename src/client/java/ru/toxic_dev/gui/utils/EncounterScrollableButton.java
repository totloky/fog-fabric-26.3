package ru.toxic_dev.gui.utils;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import ru.toxic_dev.ttrpg.encounter.EncounterEntityImage;

public class EncounterScrollableButton extends ScrollableButtonWidget {
    public EncounterScrollableButton(ScrollableButtonWidget.Builder builder) {
        super(builder);
    }
    
    public void drawSkinHeadSprite(GuiGraphicsExtractor context, EncounterEntityImage image, int x, int y, int size) {
        GuiUtils.renderEntityIcon(context, image, x, y, size);
    }
}
