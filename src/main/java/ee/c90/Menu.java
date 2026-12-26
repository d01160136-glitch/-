package ee.c90;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

public class Menu extends Screen {
    private static final int CELL = 30;
    private static int category = 0;
    private TextFieldWidget search;
    private int scroll = 0;
    private int left, top, w, h, gridX, gridY, cols, rows;

    public Menu() { super(Text.literal("Косметика")); }

    @Override
    protected void init() {
        w = Math.min(width - 10, 420);
        h = Math.min(height - 10, 220);
        left = (width - w) / 2;
        top = (height - h) / 2;
        gridX = left + 180;
        gridY = top + 30;
        cols = Math.max(1, (w - 186) / CELL);
        rows = Math.max(1, (h - 36) / CELL);
        search = new TextFieldWidget(textRenderer, gridX, top + 8, Math.min(120, w - 186), 16, Text.literal("Поиск"));
        search.setPlaceholder(Text.literal("Номер..."));
        search.setChangedListener(s -> scroll = 0);
        addDrawableChild(search);
    }

    private List<Integer> numbers() {
        List<Integer> list = new ArrayList<>();
        for (int i = 1; i <= 90; i++)
            if (String.valueOf(i).contains(search.getText().trim())) list.add(i);
        return list;
    }

    private static Identifier texture(String id, int n) {
        String folder = id.equals("wings") ? "textures/wings/" : "textures/item/";
        return Identifier.of("c90", folder + id + "_" + n + ".png");
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(left, top, left + w, top + h, 0xF0121216);
        context.fill(left + 4, top + 4, left + 90, top + h - 4, 0xFF1C1C22);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(textRenderer, title, left + 10, top + 10, 0xFFFFFFFF);
        if (client != null && client.player != null)
            InventoryScreen.drawEntity(context, left + 4, top + 22, left + 90, top + h - 4,
                    Math.min(60, h / 3), 0.0625F, mouseX, mouseY, client.player);
        for (int i = 0; i < Data.IDS.length; i++) {
            int y = top + 8 + i * 20;
            if (i == category) context.fill(left + 96, y - 4, left + 174, y + 13, 0xFF3A3A48);
            context.drawTextWithShadow(textRenderer, Data.NAMES[i], left + 100, y, 0xFFDDDDDD);
        }
        String id = Data.IDS[category];
        List<Integer> list = numbers();
        for (int i = 0; i < cols * rows; i++) {
            int index = scroll * cols + i;
            if (index >= list.size()) break;
            int n = list.get(index);
            int x = gridX + (i % cols) * CELL, y = gridY + (i / cols) * CELL;
            context.fill(x, y, x + CELL - 2, y + CELL - 2, Data.get(id) == n ? 0xFF2E7D4F : 0xFF24242C);
            int size = id.equals("wings") ? 64 : 32;
            context.drawTexture(RenderLayer::getGuiTextured, texture(id, n),
                    x + 2, y + 2, 0, 0, 24, 24, size, size, size, size);
            context.drawTextWithShadow(textRenderer, String.valueOf(n), x + 1, y + CELL - 11, 0xFFAAAAAA);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < Data.IDS.length; i++) {
                int y = top + 8 + i * 20;
                if (mouseX >= left + 96 && mouseX < left + 174 && mouseY >= y - 4 && mouseY < y + 13) {
                    category = i;
                    scroll = 0;
                    return true;
                }
            }
            if (mouseX >= gridX && mouseX < gridX + cols * CELL && mouseY >= gridY && mouseY < gridY + rows * CELL) {
                int index = (scroll + (int) (mouseY - gridY) / CELL) * cols + (int) (mouseX - gridX) / CELL;
                List<Integer> list = numbers();
                if (index < list.size()) Data.toggle(Data.IDS[category], list.get(index));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int max = Math.max(0, (numbers().size() + cols - 1) / cols - rows);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }
}
