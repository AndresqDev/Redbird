package me.qiooip.lazarus.modules.restore.support;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestInventories {

    private TestInventories() {
    }

    public static Inventory create(int size, String name) {
        Inventory inventory = mock(Inventory.class);
        ItemStack[] contents = new ItemStack[size];

        when(inventory.getSize()).thenReturn(size);
        when(inventory.getName()).thenReturn(name);
        when(inventory.getTitle()).thenReturn(name);
        when(inventory.getContents()).thenAnswer(invocation -> Arrays.copyOf(contents, contents.length));
        when(inventory.getItem(anyInt())).thenAnswer(invocation -> {
            int slot = ((Integer) invocation.getArgument(0)).intValue();
            return slot >= 0 && slot < contents.length ? contents[slot] : null;
        });
        doAnswer(invocation -> {
            int slot = ((Integer) invocation.getArgument(0)).intValue();
            if(slot >= 0 && slot < contents.length) {
                contents[slot] = (ItemStack) invocation.getArgument(1);
            }
            return null;
        }).when(inventory).setItem(anyInt(), any());
        doAnswer(invocation -> {
            ItemStack[] newContents = (ItemStack[]) invocation.getArgument(0);
            Arrays.fill(contents, null);
            if(newContents != null) {
                System.arraycopy(newContents, 0, contents, 0, Math.min(newContents.length, contents.length));
            }
            return null;
        }).when(inventory).setContents(any());
        doAnswer(invocation -> {
            Arrays.fill(contents, null);
            return null;
        }).when(inventory).clear();
        return inventory;
    }
}
