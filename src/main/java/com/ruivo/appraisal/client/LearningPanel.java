package com.ruivo.appraisal.client;

import com.ruivo.appraisal.experience.ExperienceRules;
import com.ruivo.appraisal.machine.LearningMenu;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.function.IntConsumer;

final class LearningPanel {
    private static final ResourceLocation BASE = new ResourceLocation("appraisal", "textures/gui/button_base_9.png");
    private static final ResourceLocation BOTTLE = texture("button_learning_icon");
    private static final ResourceLocation RANK = texture("learning_rank");
    private static final ResourceLocation EMPTY_RANK = texture("learning_rank_empty");
    private static final ResourceLocation BAR = new ResourceLocation("minecraft", "textures/gui/icons.png");
    private static final ResourceLocation PROGRESS = new ResourceLocation("minecraft", "hud/experience_bar_progress");

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("appraisal", "textures/gui/" + name + ".png");
    }

    private static final int ICON_X = 148;
    private static final int BUTTON_W = 45, BUTTON_GAP = 2;
    private static final int WITHDRAW_X = 29;
    private static final int DEPOSIT_X = WITHDRAW_X + BUTTON_W + BUTTON_GAP;
    private static final int UPGRADE_X = DEPOSIT_X + BUTTON_W + BUTTON_GAP;

    private LearningPanel() {}

    static Component text(String key, Object... args) {
        return Component.translatable("gui.appraisal.learning." + key, args);
    }

    private static boolean over(double x, double y, int left, int top, int w, int h) {
        return x >= left && y >= top && x < left + w && y < top + h;
    }

    static void icon(GuiGraphics g, int left, int top, int mx, int my) {
        g.blit(BASE, left + ICON_X, top + 4, 0, 0, 9, 9, 9, 9);
        g.blit(BOTTLE, left + ICON_X, top + 4, 0, 0, 9, 9, 9, 9);
        if (over(mx-left, my-top, ICON_X, 4, 9, 9)) g.fill(left+ICON_X, top+4, left+ICON_X+9, top+13, 0x50ffffff);
    }

    static boolean click(LearningMenu menu, double x, double y, int back, IntConsumer send) {
        if (!menu.learningPage()) {
            if (!over(x, y, ICON_X, 4, 9, 9)) return false;
            send.accept(LearningMenu.PAGE_LEARNING);
        } else if (over(x, y, 159, 4, 9, 9)) {
            send.accept(back);
        } else if (over(x, y, WITHDRAW_X, 51, BUTTON_W, 18)) {
            if (menu.canWithdraw()) send.accept(Screen.hasShiftDown() ? LearningMenu.FILL : LearningMenu.WITHDRAW);
        } else if (over(x, y, DEPOSIT_X, 51, BUTTON_W, 18)) {
            boolean all = Screen.hasShiftDown();
            if (menu.canDeposit(all)) send.accept(all ? LearningMenu.DEPOSIT_ALL : LearningMenu.DEPOSIT);
        } else if (over(x, y, UPGRADE_X, 51, BUTTON_W, 18)) {
            if (canUpgrade(menu)) send.accept(LearningMenu.UPGRADE);
        } else return false;
        return true;
    }

    private static boolean canUpgrade(LearningMenu menu) {
        return menu.upgradeCost() > 0 && menu.experience() >= menu.upgradeCost();
    }

    static List<Component> tooltip(LearningMenu menu, int x, int y) {
        if (!menu.learningPage()) return over(x,y,ICON_X,4,9,9) ? List.of(text("title")) : List.of();
        if (over(x,y,159,4,9,9)) return List.of(Component.translatable("gui.appraisal.back"));
        if (over(x,y,8,51,18,18) && !menu.cardPresent()) return List.of(Component.translatable("item.appraisal.experience_data_card"));
        if (over(x,y,WITHDRAW_X,51,BUTTON_W,18)) return List.of(text("step"), text("fill"));
        if (over(x,y,DEPOSIT_X,51,BUTTON_W,18)) return List.of(text("deposit_step"), text("deposit_all"));
        if (over(x,y,UPGRADE_X,51,BUTTON_W,18)) return List.of(menu.upgradeCost() == 0 ? text("max") : text("cost", menu.upgradeCost()));
        return List.of();
    }

    static void draw(GuiGraphics g, Font font, LearningMenu menu, int left, int top, int mx, int my) {
        MachineGui.background(g, left, top);
        int level = menu.learnedLevels();
        int xp = menu.experience();
        int cost = menu.upgradeCost();
        int base = menu.baseLevel();
        var baseText = Component.literal(Integer.toString(base)).withStyle(style -> style.withColor(LevelPalette.color(base)));
        var gainText = Component.literal("+ " + level).withStyle(style -> style.withColor(LevelPalette.color(base + level)));
        MachineGui.text(g, font, text("level", baseText, gainText), left+8, top+18, 123, 0x404040);
        for (int i = 0; i < ExperienceRules.MAX_UPGRADES; i++) {
            g.blit(i < level ? RANK : EMPTY_RANK, left + 137 + i*11, top+17, 0, 0, 9, 9, 9, 9);
        }
        int filled = cost == 0 ? 160 : (int)Math.min(160L, 160L * xp / cost);
        g.blit(BAR,left+8,top+30,160,5,0,64,182,5,256,256);
        if (filled > 0) g.blit(BAR,left+8,top+30,filled,5,0,69,filled*182/160,5,256,256);
        String amount = cost == 0 ? xp + " XP" : xp + " / " + cost + " XP";
        g.drawString(font, amount, left+88-font.width(amount)/2, top+38, 0x404040, false);
        MachineGui.slot(g, left+LearningMenu.CARD_X, top+LearningMenu.CARD_Y);
        MachineGui.textButton(g, font, left+WITHDRAW_X, top+51, BUTTON_W, 18, text("withdraw"), menu.canWithdraw(), mx, my);
        MachineGui.textButton(g, font, left+DEPOSIT_X, top+51, BUTTON_W, 18, text("deposit"), menu.canDeposit(Screen.hasShiftDown()), mx, my);
        MachineGui.textButton(g, font, left+UPGRADE_X, top+51, BUTTON_W, 18, text("upgrade"), canUpgrade(menu), mx, my);
    }
}
