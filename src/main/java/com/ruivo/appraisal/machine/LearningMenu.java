package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.experience.ExperienceRules;
import com.ruivo.appraisal.item.ExperienceDataCardItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.function.IntSupplier;

/** The experience card is private to this menu, never part of automation or machine drops. */
public abstract class LearningMenu extends SharingMenu {
    public static final int PAGE_LEARNING = 4;
    public static final int WITHDRAW = 110, FILL = 111, UPGRADE = 112, DEPOSIT = 113, DEPOSIT_ALL = 114;
    public static final int CARD_X = 9, CARD_Y = 52;
    private final LearningMachine machine;
    private final SimpleContainer card = new SimpleContainer(1);
    private int cardIndex;
    private final DataSlot low, high, learned, base;
    protected int page;

    protected LearningMenu(MenuType<?> type, int id, LearningMachine machine, Player viewer) {
        super(type, id, machine, viewer);
        this.machine = machine;
        low = tracked(() -> machine.experience() & 0xffff);
        high = tracked(() -> machine.experience() >>> 16);
        learned = tracked(machine::upgrades);
        base = tracked(() -> machine.getMachineLevel() - machine.upgrades());
    }

    private DataSlot tracked(IntSupplier source) {
        return new DataSlot() {
            private int value;
            @Override public int get() {
                return machine.getLevel().isClientSide ? value : source.getAsInt();
            }
            @Override public void set(int next) { value = next & 0xffff; }
        };
    }

    protected final void addLearningSlot() {
        cardIndex = slots.size();
        addSlot(new Slot(card, 0, CARD_X, CARD_Y) {
            @Override public boolean isActive() { return learningPage(); }
            @Override public boolean mayPlace(ItemStack stack) {
                return isActive() && stack.getItem() instanceof ExperienceDataCardItem;
            }
            @Override public int getMaxStackSize() { return 1; }
        });
    }

    protected final void addLearningData() {
        addDataSlot(low);
        addDataSlot(high);
        addDataSlot(learned);
        addDataSlot(base);
    }

    public final int experience() { return low.get() | (high.get() << 16); }
    public final int learnedLevels() { return learned.get(); }
    public final int baseLevel() { return base.get(); }
    public final int upgradeCost() { return ExperienceRules.upgradeCost(learnedLevels()); }
    public final boolean learningPage() { return page == PAGE_LEARNING; }
    public final boolean cardPresent() { return card.getItem(0).getItem() instanceof ExperienceDataCardItem; }
    public final boolean canWithdraw() {
        return cardPresent() && experience() > 0
                && ExperienceDataCardItem.getStoredExperience(card.getItem(0)) < ExperienceRules.CARD_CAPACITY;
    }

    private int depositAmount(boolean all) {
        if (!cardPresent()) return 0;
        int target = all ? Integer.MAX_VALUE : upgradeCost();
        int stored = ExperienceDataCardItem.getStoredExperience(card.getItem(0));
        return Math.max(0, Math.min(stored, target - experience()));
    }

    public final boolean canDeposit(boolean all) { return depositAmount(all) > 0; }

    protected final boolean changePage(Player player, int next) {
        if (learningPage() && next != PAGE_LEARNING && !player.level().isClientSide) clearContainer(player, card);
        page = next;
        broadcastChanges();
        return true;
    }

    protected final boolean learningButton(Player player, int id) {
        if (id == PAGE_LEARNING) return changePage(player, id);
        if (!learningPage() || player.level().isClientSide || !stillValid(player) || machine.isRemoved()
                || player.level().getBlockEntity(machine.getBlockPos()) != machine) return false;
        if (id == UPGRADE) {
            if (!machine.upgrade()) return false;
            player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.75F, 1.0F);
        } else if (id == DEPOSIT || id == DEPOSIT_ALL) {
            int amount = depositAmount(id == DEPOSIT_ALL);
            if (amount == 0) return false;
            ItemStack stack = card.getItem(0);
            ExperienceDataCardItem.setStoredExperience(stack, ExperienceDataCardItem.getStoredExperience(stack) - amount);
            machine.learn(amount);
            machine.setChanged();
            card.setChanged();
        } else if ((id == WITHDRAW || id == FILL) && canWithdraw()) {
            ItemStack stack = card.getItem(0);
            int stored = ExperienceDataCardItem.getStoredExperience(stack);
            int target = id == FILL ? ExperienceRules.CARD_CAPACITY : ExperienceRules.nextStoreTarget(stored);
            int amount = machine.withdraw(target - stored);
            ExperienceDataCardItem.setStoredExperience(stack, stored + amount);
            card.setChanged();
        } else return false;
        broadcastChanges();
        return true;
    }

    protected final ItemStack moveLearningCard(int index) {
        Slot slot = slots.get(index);
        if (!slot.isActive() || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == cardIndex) {
            if (!moveItemStackTo(stack, cardIndex + 1, slots.size(), true)) return ItemStack.EMPTY;
        } else if (index < cardIndex || !slots.get(cardIndex).mayPlace(stack)
                || !moveItemStackTo(stack, cardIndex, cardIndex + 1, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) clearContainer(player, card);
    }
}
