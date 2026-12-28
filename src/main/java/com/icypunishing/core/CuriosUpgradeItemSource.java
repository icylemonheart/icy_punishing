package com.icypunishing.core;

import com.icylib.menu.UpgradeMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.List;

public class CuriosUpgradeItemSource implements UpgradeMenu.UpgradeItemSource {
    @Override
    public List<ItemStack> getStacks(Player player) {
        List<ItemStack> stacks = new ArrayList<>();
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> inv.getCurios().values().forEach(handler -> {
            var sh = handler.getStacks();
            for (int i = 0; i < sh.getSlots(); i++) {
                ItemStack s = sh.getStackInSlot(i);
                if (!s.isEmpty()) {
                    stacks.add(s);
                }
            }
        }));
        return stacks;
    }

    @Override
    public void markChanged(Player player) {
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> inv.getCurios().values().forEach(handler -> {
            var sh = handler.getStacks();
            for (int i = 0; i < sh.getSlots(); i++) {
                sh.setStackInSlot(i, sh.getStackInSlot(i));
            }
        }));
    }
}
