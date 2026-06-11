package com.lifeciv.gui;

import com.lifeciv.model.WorkType;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

final class CivGuiHolder implements InventoryHolder {
    enum MenuType {
        MAIN,
        WORK
    }

    private final MenuType menuType;
    private final Map<Integer, WorkType> workSlots = new HashMap<>();
    private Inventory inventory;

    CivGuiHolder(MenuType menuType) {
        this.menuType = menuType;
    }

    MenuType menuType() {
        return menuType;
    }

    void inventory(Inventory inventory) {
        this.inventory = inventory;
    }

    void workSlot(int slot, WorkType workType) {
        workSlots.put(slot, workType);
    }

    WorkType workType(int slot) {
        return workSlots.get(slot);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
