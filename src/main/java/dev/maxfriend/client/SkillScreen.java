package dev.maxfriend.client;

import dev.maxfriend.Net;
import dev.maxfriend.Skill;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

public class SkillScreen extends Screen {
    private static final String[] TABS = {"Инструменты", "Бой", "Шахта", "Крафт"};
    private static final int[] COLORS = {0xC98B4B, 0xE0524F, 0x59C8E6, 0x74D66B};
    private final ItemStack[] icons = {
            new ItemStack(Items.WOODEN_PICKAXE), new ItemStack(Items.IRON_PICKAXE),
            new ItemStack(Items.WOODEN_SWORD), new ItemStack(Items.DIAMOND_SWORD),
            new ItemStack(Items.LANTERN), new ItemStack(Items.CRAFTING_TABLE)};
    private final float[] glow = new float[Skill.values().length];
    private final long opened = Util.getMeasuringTimeMs();
    private Net.Open state;
    private int tab = 0;

    public SkillScreen(Net.Open state) {
        super(Text.literal("Макс"));
        this.state = state;
    }

    public void update(Net.Open state) { this.state = state; }

    private boolean has(int i) { return (state.mask() & (1 << i)) != 0; }

    // позиция узла: по порядку внутри вкладки, слева направо
    private int nodeX(int i) {
        int count = 0, index = 0;
        for (Skill s : Skill.values()) {
            if (s.tab != tab) continue;
            if (s.ordinal() < i) index++;
            count++;
        }
        return width / 2 - (count - 1) * 40 + index * 80 - 16;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        float open = Math.min(1f, (Util.getMeasuringTimeMs() - opened) / 250f);
        float ease = 1 - (1 - open) * (1 - open) * (1 - open);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, (1 - ease) * 40, 0);

        int cx = width / 2, top = height / 2 - 80;
        ctx.fill(cx - 150, top, cx + 150, top + 160, 0xE0141418);
        ctx.drawBorder(cx - 150, top, 300, 160, 0xFF000000 | COLORS[tab]);
        ctx.drawCenteredTextWithShadow(textRenderer, "Макс  •  очки: " + state.points(), cx, top + 8, 0xFFFFFF);
        for (int t = 0; t < TABS.length; t++) {
            int x = cx - 144 + t * 72;
            ctx.fill(x, top + 22, x + 70, top + 38, t == tab ? 0xFF000000 | COLORS[t] : 0xFF2A2A32);
            ctx.drawCenteredTextWithShadow(textRenderer, TABS[t], x + 35, top + 26, 0xFFFFFF);
        }

        Skill hovered = null;
        int y = top + 75;
        for (Skill s : Skill.values()) {
            if (s.tab != tab) continue;
            int i = s.ordinal(), x = nodeX(i);
            boolean over = mouseX >= x && mouseX < x + 32 && mouseY >= y && mouseY < y + 32;
            if (over) hovered = s;
            glow[i] = MathHelper.lerp(Math.min(1f, delta * 0.4f), glow[i], over ? 1f : 0f);
            for (int r = 6; r >= 1; r--) {
                int alpha = (int) (glow[i] * (44 - r * 6));
                if (alpha > 0) ctx.fill(x - r, y - r, x + 32 + r, y + 32 + r, alpha << 24 | COLORS[tab]);
            }
            ctx.fill(x, y, x + 32, y + 32, has(i) ? 0xFF3A3A20 : 0xFF25252C);
            ctx.drawBorder(x, y, 32, 32, has(i) ? 0xFFFFD35A : 0xFF000000 | COLORS[tab]);
            ctx.drawItem(icons[i], x + 8, y + 8);
        }
        if (hovered != null) {
            int i = hovered.ordinal();
            String status = has(i) ? "§aИзучено"
                    : hovered.parent >= 0 && !has(hovered.parent) ? "§cСначала: " + Skill.values()[hovered.parent].title
                    : state.points() < 1 ? "§cНет очков" : "§eНажми, чтобы изучить (1 очко)";
            ctx.drawCenteredTextWithShadow(textRenderer, hovered.title, cx, top + 118, 0xFFD35A);
            ctx.drawCenteredTextWithShadow(textRenderer, hovered.hint, cx, top + 131, 0xCCCCCC);
            ctx.drawCenteredTextWithShadow(textRenderer, status, cx, top + 144, 0xFFFFFF);
        }
        ctx.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int cx = width / 2, top = height / 2 - 80;
        for (int t = 0; t < TABS.length; t++) {
            int x = cx - 144 + t * 72;
            if (mx >= x && mx < x + 70 && my >= top + 22 && my < top + 38) { tab = t; return true; }
        }
        for (Skill s : Skill.values()) {
            int x = nodeX(s.ordinal()), y = top + 75;
            if (s.tab == tab && mx >= x && mx < x + 32 && my >= y && my < y + 32) {
                ClientPlayNetworking.send(new Net.Learn(state.entity(), s.ordinal()));
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}
