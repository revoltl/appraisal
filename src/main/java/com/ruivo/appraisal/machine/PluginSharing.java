package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.AppraisalConfig;
import com.ruivo.appraisal.plugin.MachinePluginStats;
import com.ruivo.appraisal.plugin.ModelPluginItem;
import com.ruivo.appraisal.plugin.PluginAggregator;
import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.PluginStat;
import com.ruivo.appraisal.plugin.PluginStats;
import com.ruivo.appraisal.registry.ModTags;
import com.ruivo.appraisal.registry.ModAttachments;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

import java.util.*;

/** One transient index per loaded chunk. Only actual box slots are ever published. */
public final class PluginSharing {
    public enum State { OFF, IDLE, ACTIVE, CONFLICT }
    public enum Result { OK, LIMIT, PARTIAL, UNSUPPORTED, EXCLUDED, LOCAL, OFF, CONFLICT }
    public record Cell(PluginItem item, int count, int local, int applied, Result result) {}
    public record Page(BlockPos pos, State state, List<Cell> cells) {}
    public record View(List<Page> pages) {
        public static final View EMPTY = new View(List.of());
        PluginStats aggregate(List<ItemStack> local) {
            for (Page page : pages) {
                for (Cell cell : page.cells) {
                    if (cell.applied > 0) local.add(new ItemStack(cell.item, cell.applied));
                }
            }
            return PluginAggregator.aggregate(local);
        }

        int color() {
            boolean active = false;
            for (Page page : pages) for (Cell cell : page.cells) {
                if (cell.result == Result.LIMIT || cell.result == Result.PARTIAL) return 0xffbd42;
                active |= cell.applied > 0;
            }
            return active ? 0x43ffe4 : 0x9498a3;
        }
    }

    private final Set<SharingMachine> receivers = new HashSet<>();
    // Coordinate order makes the winning slots deterministic after chunk reloads.
    private final Map<BlockPos, SharingTowerBlockEntity> towers = new TreeMap<>();
    private List<Page> sources = List.of();

    void join(SharingMachine machine) {
        receivers.add(machine);
        if (!sources.isEmpty()) machine.sharingChanged();
        if (machine instanceof PluginBoxBlockEntity) boxChanged(machine.getBlockPos());
    }

    void leave(SharingMachine machine) {
        receivers.remove(machine);
    }

    void join(SharingTowerBlockEntity tower) {
        if (towers.isEmpty()) tower.getLevel().getData(ModAttachments.SHARING_CHUNKS).add(this);
        towers.put(tower.getBlockPos(), tower);
        rebuild();
    }

    void leave(SharingTowerBlockEntity tower, boolean unloading) {
        if (!towers.remove(tower.getBlockPos(), tower)) return;
        if (towers.isEmpty()) tower.getLevel().getData(ModAttachments.SHARING_CHUNKS).remove(this);
        // Never fetch another block entity while the chunk is unloading.
        if (!unloading) rebuild();
        else if (towers.isEmpty()) sources = List.of();
    }

    public static void reload(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (PluginSharing index : level.getData(ModAttachments.SHARING_CHUNKS)) index.rebuild();
        }
    }

    void boxChanged(BlockPos pos) {
        if (!towers.isEmpty() && towers.containsKey(pos.above())) rebuild();
    }

    void rebuild() {
        int max = AppraisalConfig.MAX_SHARING_TOWERS.get();
        int count = 0;
        for (var tower : towers.values()) if (tower.enabled()) count++;
        List<Page> next = new ArrayList<>();
        for (var tower : towers.values()) {
            State state = !tower.enabled() || max == 0 ? State.OFF
                    : max > 0 && count > max ? State.CONFLICT : State.IDLE;
            var box = tower.box();
            List<Cell> cells = new ArrayList<>(9);
            for (int i = 0; i < 9; i++) {
                ItemStack stack = box == null ? ItemStack.EMPTY : box.inventory.getStackInSlot(PluginBoxBlockEntity.TOOLS + i);
                PluginItem item = stack.getItem() instanceof PluginItem plugin ? plugin : null;
                boolean eligible = item != null && !(item instanceof ModelPluginItem)
                        && !item.spec().isEmpty() && !stack.is(ModTags.Items.SHARING_BLACKLIST);
                if (eligible && state == State.IDLE) state = State.ACTIVE;
                cells.add(new Cell(item, stack.getCount(), 0, 0, eligible ? Result.OK : Result.EXCLUDED));
            }
            tower.setStatus(state);
            next.add(new Page(tower.getBlockPos(), state, List.copyOf(cells)));
        }
        if (sources.equals(next)) return;
        sources = List.copyOf(next);
        for (SharingMachine machine : receivers) machine.sharingChanged();
    }

    View resolve(SharingMachine machine, List<ItemStack> local) {
        if (sources.isEmpty()) return View.EMPTY;
        Map<PluginItem, Integer> installed = new IdentityHashMap<>();
        for (ItemStack stack : local) {
            if (stack.getItem() instanceof PluginItem plugin) installed.merge(plugin, stack.getCount(), Integer::sum);
        }
        Map<PluginItem, Integer> used = new IdentityHashMap<>(installed);
        List<Page> pages = new ArrayList<>();
        for (Page source : sources) {
            List<Cell> cells = new ArrayList<>(9);
            for (Cell slot : source.cells) {
                PluginItem item = slot.item;
                int own = installed.getOrDefault(item, 0);
                int accepted = 0;
                Result reason = slot.result;
                if (source.state == State.CONFLICT) reason = Result.CONFLICT;
                else if (source.state == State.OFF) reason = Result.OFF;
                else if (machine.getBlockPos().equals(source.pos.below())) reason = Result.LOCAL;
                else if (reason == Result.OK) {
                    if (!supports(machine, item)) reason = Result.UNSUPPORTED;
                    else {
                        int remaining = item.installLimit() - used.getOrDefault(item, 0);
                        accepted = Math.clamp(remaining, 0, slot.count);
                        used.merge(item, accepted, Integer::sum);
                        if (accepted < slot.count) reason = accepted == 0 ? Result.LIMIT : Result.PARTIAL;
                    }
                }
                cells.add(new Cell(item, slot.count, own, accepted, reason));
            }
            pages.add(new Page(source.pos, source.state, List.copyOf(cells)));
        }
        return new View(List.copyOf(pages));
    }

    // A surcharge alone must never make an otherwise useless plugin eligible.
    private static boolean supports(SharingMachine target, PluginItem item) {
        Set<PluginStat> accepted = switch (target) {
            case AppraisalMachineBlockEntity ignored -> MachinePluginStats.APPRAISAL_MACHINE;
            case ModelTrainerBlockEntity ignored -> MachinePluginStats.MODEL_TRAINER;
            case DecayGeneratorBlockEntity ignored -> MachinePluginStats.DECAY_GENERATOR;
            case LavaGeneratorBlockEntity ignored -> MachinePluginStats.LAVA_GENERATOR;
            case PluginBoxBlockEntity ignored -> MachinePluginStats.PLUGIN_BOX;
            default -> Set.of();
        };
        for (PluginStat stat : item.spec().values().keySet()) {
            if (stat == PluginStat.ENERGY_CONSUMPTION && item.spec().get(stat) >= 0) continue;
            if (accepted.contains(stat)) return true;
        }
        return false;
    }

    int activeReceivers() {
        int count = 0;
        for (SharingMachine machine : receivers) {
            if (machine.sharingView().pages().stream().anyMatch(page -> page.cells().stream().anyMatch(c -> c.applied() > 0))) count++;
        }
        return count;
    }

    public Map<BlockPos, Integer> highlights() {
        Map<BlockPos, Integer> colors = new HashMap<>();
        for (SharingMachine machine : receivers) colors.put(machine.getBlockPos(), machine.sharingView().color());
        for (Page page : sources) if (page.state == State.CONFLICT) colors.put(page.pos, 0xff3851);
        return colors;
    }

    int enabledCount() {
        return (int) towers.values().stream().filter(SharingTowerBlockEntity::enabled).count();
    }
}
