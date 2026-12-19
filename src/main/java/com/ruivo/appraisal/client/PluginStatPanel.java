package com.ruivo.appraisal.client;

import com.ruivo.appraisal.plugin.PluginStat;
import com.ruivo.appraisal.plugin.PluginStats;
import com.ruivo.appraisal.plugin.PluginTooltip;
import com.ruivo.appraisal.plugin.tool.PluginSlotLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** 每个界面独立持有两栏滚动状态。只有插件统计变化时才重新排版。 */
final class PluginStatPanel {
    private static final net.minecraft.resources.ResourceLocation DISPENSER =
            new net.minecraft.resources.ResourceLocation("minecraft", "textures/gui/container/dispenser.png");
    private static final int TOP = PluginSlotLayout.ORIGIN_Y - 1;
    private static final int WIDTH = 53;
    private static final int HEIGHT = 3 * PluginSlotLayout.SLOT_STEP;
    private static final int ROWS = HEIGHT / 9;
    private final Column energy = new Column(6);
    private final Column appraisal = new Column(117);
    private final Set<PluginStat> visible;
    private PluginStats previous;

    PluginStatPanel(Set<PluginStat> visible) {
        this.visible = visible;
    }

    void render(GuiGraphics graphics, Font font, PluginStats stats, int left, int top) {
        // Native dispenser cells begin at (61,16), with 16px icons inset by one.
        graphics.blit(DISPENSER, left, top, 0, 0, 176, 166, 256, 256);
        if (!stats.equals(previous)) {
            previous = stats;
            energy.lines.clear();
            appraisal.lines.clear();
            for (PluginStat stat : PluginStat.values()) {
                if (!visible.contains(stat)) continue;
                String value = statValue(stats, stat);
                if (value == null) continue;
                Column column = stat.group() == PluginStat.Group.LEFT ? energy : appraisal;
                Component label = Component.translatable(stat.labelKey());
                Component text = stat == PluginStat.PARALLEL_THREADS || value.isEmpty()
                        ? label.copy().append(value)
                        : Component.translatable("gui.appraisal.plugin.stat.line", label, value);
                column.lines.add(new Line(stat, text, statColor(stats, stat)));
            }
            if (energy.lines.isEmpty() && appraisal.lines.isEmpty()) {
                appraisal.lines.add(new Line(null, Component.translatable("gui.appraisal.plugin.none"), 0xAAAAAA));
            }
        }
        energy.draw(graphics, font, left, top + TOP);
        appraisal.draw(graphics, font, left, top + TOP);
    }

    boolean scroll(double x, double y, double delta) {
        return y >= TOP && y < TOP + HEIGHT && delta != 0
                && (energy.scroll(x, delta) || appraisal.scroll(x, delta));
    }

    private record Line(PluginStat stat, Component text, int color) {}

    PluginStat hovered(int x, int y) {
        if (y < TOP || y >= TOP + HEIGHT) return null;
        Column column = x < appraisal.x ? energy : appraisal;
        if (x < column.x || x >= column.x + WIDTH) return null;
        int row = (y - TOP) / 9 + column.offset;
        return row < column.lines.size() ? column.lines.get(row).stat() : null;
    }

    static String contribution(PluginStats stats, PluginStat stat) {
        if (stat == PluginStat.BLOCK_CONSUMPTION) return percent(stats.blockConsumption(), true);
        String result = statValue(stats, stat);
        if (result == null) return "—";
        return result.isEmpty() ? Component.translatable("gui.appraisal.plugin.void_on").getString() : result;
    }

    private static final class Column {
        final List<Line> lines = new ArrayList<>();
        final int x;
        int offset;

        Column(int x) {
            this.x = x;
        }

        boolean scroll(double mouseX, double delta) {
            if (mouseX < x || mouseX >= x + WIDTH || lines.size() <= ROWS) return false;
            offset = net.minecraft.util.Mth.clamp(offset + (delta > 0 ? -1 : 1), 0, lines.size() - ROWS);
            return true;
        }

        void draw(GuiGraphics g, Font font, int left, int y) {
            int start = left + x;
            int end = start + WIDTH;
            g.fill(start - 1, y - 1, end + 1, y + HEIGHT + 1, 0xFF444444);
            g.fill(start, y, end + 1, y + HEIGHT + 1, 0xFFFFFFFF);
            g.fill(start, y, end, y + HEIGHT, 0xFF101115);
            boolean overflow = lines.size() > ROWS;
            offset = Math.min(offset, Math.max(0, lines.size() - ROWS));
            if (overflow) {
                int rail = end - 2;
                int thumb = HEIGHT * ROWS / lines.size();
                int pos = y + (HEIGHT - thumb) * offset / (lines.size() - ROWS);
                g.fill(rail, y, rail + 2, y + HEIGHT, 0xFF444850);
                g.fill(rail, pos, rail + 2, pos + thumb, 0xFFAAFFEA);
            }
            for (int i = 0; i < ROWS && i + offset < lines.size(); i++) {
                Line line = lines.get(i + offset);
                MachineGui.text(g, font, line.text(), start + 1, y + i * 9,
                        WIDTH - (overflow ? 4 : 2), line.color());
            }
        }
    }

    private static String statValue(PluginStats stats, PluginStat stat) {
        return switch (stat) {
            case APPRAISAL_LEVEL -> stats.levelBonus() == 0
                    ? null
                    : String.format(Locale.ROOT, "%+d", stats.levelBonus());
            case PARALLEL_THREADS -> stats.parallelThreads() == 0
                    ? null : String.format(Locale.ROOT, "%+d", stats.parallelThreads());
            case APPRAISAL_SPEED -> stats.appraisalSpeed() == 0.0D
                    ? null
                    : percent(stats.appraisalSpeed(), true);
            case PRODUCT_CHANCE -> stats.productChance() == 0.0D
                    ? null
                    : percent(stats.productChance(), true);
            case BLOCK_CONSUMPTION -> stats.blockConsumption() == 0.0D
                    ? null
                    : percent(stats.blockConsumeChance(), false);
            case ENERGY_CONSUMPTION -> stats.energyConsumption() == 0.0D
                    ? null
                    : percent(stats.energyConsumption(), true);
            case CAPACITY -> stats.capacity() == 0.0D
                    ? null
                    : percent(stats.capacityMultiplier() - 1.0D, true);
            case TRANSFER -> stats.transfer() == 0.0D
                    ? null
                    : percent(stats.transferMultiplier() - 1.0D, true);
            case COOLANT_CONSUMPTION -> stats.coolantConsumption() == 0.0D
                    ? null
                    : percent(stats.coolantFraction(), false);
            case GENERATOR_EFFICIENCY -> stats.generatorEfficiency() == 0.0D
                    ? null
                    : percent(stats.generatorEfficiency(), true);
            case SOLAR_GENERATION -> stats.solarGeneration() == 0.0D
                    ? null
                    : String.format(Locale.ROOT, "%+.0f FE/t", stats.solarGeneration());
            case STACK_SIZE -> stats.stackMultiplier() == 1.0D
                    ? null
                    : "×" + (int) Math.round(stats.stackMultiplier());
            case INFINITE_POSSIBILITY -> stats.infinitePossibility() ? "" : null;
            case EXPERIENCE_LEARNING -> stats.experienceLearning()
                    ? Component.translatable("gui.appraisal.plugin.void_on").getString() : null;
            case VOID -> stats.voidEnabled()
                    ? Component.translatable("gui.appraisal.plugin.void_on").getString()
                    : null;
        };
    }

    private static String percent(double value, boolean signed) {
        return String.format(Locale.ROOT, signed ? "%+.0f%%" : "%.0f%%", value * 100.0D);
    }

    private static int statColor(PluginStats stats, PluginStat stat) {
        return switch (stat) {
            case APPRAISAL_LEVEL -> stats.levelBonus() > 0
                    ? PluginTooltip.GOOD_COLOR
                    : stats.levelBonus() < 0 ? PluginTooltip.BAD_COLOR : 0x808080;
            case PARALLEL_THREADS -> stats.parallelThreads() > 0
                    ? PluginTooltip.GOOD_COLOR : PluginTooltip.BAD_COLOR;
            case APPRAISAL_SPEED -> stats.appraisalSpeed() > 0
                    ? PluginTooltip.GOOD_COLOR : PluginTooltip.BAD_COLOR;
            case PRODUCT_CHANCE -> stats.productChance() > 0
                    ? PluginTooltip.GOOD_COLOR : PluginTooltip.BAD_COLOR;
            case BLOCK_CONSUMPTION -> stats.blockConsumption() < 0
                    ? PluginTooltip.GOOD_COLOR : PluginTooltip.BAD_COLOR;
            case ENERGY_CONSUMPTION -> stats.energyConsumption() < 0
                    ? PluginTooltip.GOOD_COLOR : PluginTooltip.BAD_COLOR;
            case CAPACITY -> stats.capacity() > 0
                    ? PluginTooltip.GOOD_COLOR : PluginTooltip.BAD_COLOR;
            case TRANSFER -> stats.transfer() > 0
                    ? PluginTooltip.GOOD_COLOR : PluginTooltip.BAD_COLOR;
            case COOLANT_CONSUMPTION -> stats.coolantConsumption() > 0
                    ? PluginTooltip.BAD_COLOR : PluginTooltip.GOOD_COLOR;
            case GENERATOR_EFFICIENCY -> stats.generatorEfficiency() > 0
                    ? PluginTooltip.GOOD_COLOR : PluginTooltip.BAD_COLOR;
            case SOLAR_GENERATION -> stats.solarGeneration() > 0
                    ? PluginTooltip.GOOD_COLOR : PluginTooltip.BAD_COLOR;
            case STACK_SIZE -> PluginTooltip.GOOD_COLOR;
            case VOID, EXPERIENCE_LEARNING, INFINITE_POSSIBILITY -> PluginTooltip.GOOD_COLOR;
        };
    }
}
