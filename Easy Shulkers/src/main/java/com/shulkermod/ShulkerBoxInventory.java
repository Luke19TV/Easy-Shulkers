package com.shulkermod;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;

import java.util.ArrayList;
import java.util.List;

public class ShulkerBoxInventory extends SimpleInventory {
    private final ItemStack shulkerStack;

    public ShulkerBoxInventory(ItemStack stack) {
        super(27);
        this.shulkerStack = stack;
        loadFromStack();
    }

    private void loadFromStack() {
        ContainerComponent container = shulkerStack.getOrDefault(
                DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT
        );
        DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);
        container.copyTo(items);
        for (int i = 0; i < 27; i++) {
            this.setStack(i, items.get(i));
        }
    }

    private void saveToStack() {
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < this.size(); i++) {
            items.add(this.getStack(i));
        }
        shulkerStack.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(items));
    }

    @Override
    public void markDirty() {
        super.markDirty();
        saveToStack();
    }
}
