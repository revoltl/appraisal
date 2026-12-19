package com.ruivo.appraisal.client;

import com.ruivo.appraisal.machine.PluginSharing;
import com.ruivo.appraisal.machine.SharingMenu;
import com.ruivo.appraisal.plugin.tool.PluginSlotLayout;
import com.ruivo.appraisal.plugin.PluginAggregator;
import com.ruivo.appraisal.plugin.PluginStats;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Locale;

/** Toolbar and ghost icons shared by the three machine screens. */
final class SharingPanel {
    private static final ResourceLocation BASE = icon("button_base_9");
    private static final ResourceLocation SHARE = icon("button_sharing_icon");
    private static final ResourceLocation LOCAL = icon("button_plugin_icon");
    private static final ResourceLocation PREV = icon("button_prev_icon");
    private static final ResourceLocation NEXT = icon("button_next_icon");
    private int page;
    private PluginSharing.View breakdownView;
    private PluginStats localStats, sharedStats;
    private PluginSharing.Page last;
    private final ItemStack[] icons = new ItemStack[9];

    private static ResourceLocation icon(String key) {
        return new ResourceLocation("appraisal", "textures/gui/" + key + ".png");
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("gui.appraisal.sharing." + key, args);
    }

    private static boolean over(double x, double y, int start) {
        return x >= start && x < start + 9 && y >= 4 && y < 13;
    }

    private static void button(GuiGraphics g, int x, int y, ResourceLocation icon, boolean hover) {
        g.blit(BASE, x, y, 0, 0, 9, 9, 9, 9);
        g.blit(icon, x, y, 0, 0, 9, 9, 9, 9);
        if (hover) g.fill(x, y, x + 9, y + 9, 0x40ffffff);
    }

    boolean click(SharingMenu menu, double x, double y, int localButton, java.util.function.IntConsumer send) {
        if (over(x,y,148)) {
            send.accept(menu.sharingPage() ? localButton : SharingMenu.PAGE_SHARE);
            return true;
        }
        if (!menu.sharingPage()) return false;
        if (over(x,y,126) && page > 0) { page--; return true; }
        if (over(x,y,137) && page + 1 < menu.view().pages().size()) { page++; return true; }
        return x >= 61 && x < 115 && y >= 16 && y < 70;
    }

    void draw(GuiGraphics g, Font font, SharingMenu menu, PluginStatPanel panel, int left, int top, int mx, int my) {
        int x = mx - left, y = my - top;
        boolean shared = menu.sharingPage();
        button(g, left+148, top+4, shared ? LOCAL : SHARE, over(x,y,148));
        if (over(x,y,148)) g.renderTooltip(font, text(shared ? "local" : "title"), mx, my);
        var stat = panel.hovered(x, y);
        if (stat != null && !menu.view().pages().isEmpty()) {
            if (breakdownView != menu.view()) {
                breakdownView = menu.view();
                var local = new ArrayList<ItemStack>(9);
                var extra = new ArrayList<ItemStack>();
                for (int i = 0; i < 9; ++i) local.add(menu.getPluginStack(i));
                for (var source : breakdownView.pages()) for (var cell : source.cells()) {
                    if (cell.applied() > 0) extra.add(new ItemStack(cell.item(), cell.applied()));
                }
                localStats = PluginAggregator.aggregate(local);
                sharedStats = PluginAggregator.aggregate(extra);
            }
            g.renderComponentTooltip(font, java.util.List.of(Component.translatable(stat.labelKey()),
                    text("own_value", PluginStatPanel.contribution(localStats, stat)).copy().withStyle(style -> style.withColor(0xc0c8d2)),
                    text("shared_value", PluginStatPanel.contribution(sharedStats, stat)).copy().withStyle(style -> style.withColor(0x5cffe1))), mx, my);
        }
        if (!shared) return;
        var pages = menu.view().pages();
        page = net.minecraft.util.Mth.clamp(page, 0, Math.max(0, pages.size()-1));
        if (pages.isEmpty()) {
            g.fill(left+61,top+16,left+115,top+70,0xd012141c);
            MachineGui.text(g, font, text("empty"), left+63, top+39, 50, 0xffeeeeee);
            return;
        }
        if (page > 0) button(g, left+126, top+4, PREV, over(x,y,126));
        if (page + 1 < pages.size()) button(g, left+137, top+4, NEXT, over(x,y,137));
        var source = pages.get(page);
        if (source != last) {
            last = source;
            for (int i = 0; i < 9; ++i) {
                var cell = source.cells().get(i);
                icons[i] = cell.item() == null ? ItemStack.EMPTY : new ItemStack(cell.item(), cell.count());
            }
        }
        int hovered = -1;
        for (int i = 0; i < 9; ++i) {
            if (icons[i].isEmpty()) continue;
            int sx = left + PluginSlotLayout.slotX(i), sy = top + PluginSlotLayout.slotY(i);
            var cell = source.cells().get(i);
            g.renderItem(icons[i], sx, sy);
            g.pose().pushPose();
            g.pose().translate(0,0,180);
            switch (cell.result()) {
                case LIMIT, CONFLICT -> warning(g, sx, sy, 0xff394c);
                case PARTIAL -> warning(g, sx, sy, 0xffbd33);
                case OK -> {
                    g.fill(sx,sy,sx+4,sy+1,0xff5cffe1);
                    g.fill(sx,sy,sx+1,sy+4,0xff5cffe1);
                }
                default -> g.fill(sx,sy,sx+16,sy+16,0x990d1018);
            }
            if (mx >= sx && mx < sx+16 && my >= sy && my < sy+16) {
                hovered = i;
                g.fill(sx,sy,sx+16,sy+16,0x40ffffff);
            }
            g.pose().popPose();
            g.renderItemDecorations(font, icons[i], sx, sy);
        }
        if (hovered >= 0) {
            var cell = source.cells().get(hovered);
            var tooltip = new ArrayList<Component>();
            tooltip.add(icons[hovered].getHoverName());
            int max = cell.item().installLimit();
            tooltip.add(text("installed", cell.local(), max == Integer.MAX_VALUE ? "∞" : String.valueOf(max)).copy().withStyle(style -> style.withColor(0xbbc3d3)));
            tooltip.add(text("applied", cell.applied(), cell.count()).copy().withStyle(style -> style.withColor(0xbbc3d3)));
            int color = switch (cell.result()) {
                case OK -> 0x5cffe1;
                case LIMIT, CONFLICT -> 0xff5c69;
                case PARTIAL -> 0xffcf5c;
                default -> 0xaaaaaa;
            };
            tooltip.add(text(cell.result() == PluginSharing.Result.LOCAL ? "local_source" : cell.result().name().toLowerCase(Locale.ROOT)).copy().withStyle(style -> style.withColor(color)));
            tooltip.add(text("origin", source.pos().toShortString()).copy().withStyle(style -> style.withColor(0x8994aa)));
            g.renderComponentTooltip(font, tooltip, mx, my);
        }
    }

    void label(GuiGraphics g, Font font, SharingMenu menu) {
        var pages = menu.view().pages();
        var title = text("title").copy();
        if (!pages.isEmpty()) {
            var state = pages.get(Math.min(page, pages.size()-1)).state();
            if (pages.size() > 1) title.append(" " + (Math.min(page+1,pages.size())) + "/" + pages.size());
            if (state != PluginSharing.State.ACTIVE) title.append(" ").append(text(state.name().toLowerCase(Locale.ROOT)));
        }
        g.drawString(font, font.substrByWidth(title, 116).getString(), 8, AppraisalContainerScreen.TITLE_Y, 0x404040, false);
    }

    private static void warning(GuiGraphics g, int x, int y, int color) {
        int phase = (int) (Util.getMillis() / 85 % 8);
        g.fill(x,y,x+16,y+16,0x38000000 | color);
        for (int j = 0; j < 16; j++) {
            for (int i = ((phase-j)&7)-8; i < 16; i+=8) {
                if (i+3 > 0) g.fill(x+Math.max(i,0),y+j,x+Math.min(i+3,16),y+j+1,0x92000000 | color);
            }
        }
    }
}
