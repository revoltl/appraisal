package com.ruivo.appraisal.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import java.util.List;
import java.util.stream.Stream;

public record CardContents(List<ItemStack> stacks) {
    public int getSlots(){return stacks.size();}
    public ItemStack getStackInSlot(int index){return stacks.get(index);}
    public Stream<ItemStack> stream(){return stacks.stream();}
    public Stream<ItemStack> nonEmptyStream(){return stream().filter(stack -> !stack.isEmpty());}
    public static CardContents read(ItemStack stack) {
        var root=stack.getTagElement("appraisal");
        if(root==null)return new CardContents(List.of());
        var list=root.getList("samples",Tag.TAG_COMPOUND);
        return new CardContents(list.stream().limit(27).map(tag->ItemStack.of((CompoundTag)tag)).toList());
    }
    public static void write(ItemStack stack,List<ItemStack> items){
        var list=new ListTag();
        for(var sample:items)list.add(sample.save(new CompoundTag()));
        stack.getOrCreateTagElement("appraisal").put("samples",list);
    }
}
