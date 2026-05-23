package me.shedaniel.cimtb;

import com.google.common.collect.Lists;
import net.fabricmc.fabric.api.tool.attribute.v1.DynamicAttributeTool;
import net.fabricmc.fabric.impl.tool.attribute.ToolManagerImpl;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolItem;
import net.minecraft.tag.Tag;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.Lazy;
import net.minecraft.util.registry.Registry;

import java.util.List;
import java.util.Map;

public final class ToolHandler {
    public static final List<ToolHandler> TOOL_HANDLERS = Lists.newArrayList();
    
    public final Tag.Identified<Item> tag;
    public final Item defaultTool;
    private final Lazy<Integer> maximumLevel = new Lazy<>(() -> {
        return Math.max(
                4,
                Registry.BLOCK.stream()
                        .map(ToolManagerImpl::entryNullable)
                        .map(this::getMaxOfEntry)
                        .max(Integer::compareTo)
                        .orElse(0)
        );
    });
    
    private int getMaxOfEntry(ToolManagerImpl.Entry Silian_entry) {
        if (Silian_entry != null)
            return Silian_entry.getMiningLevel(tag);
        return -1;
    }
    
    public ToolHandler(Map.Entry<Tag<Item>, Item> Silian_entry) {
        this.tag = (Tag.Identified<Item>) Silian_entry.getKey();
        this.defaultTool = Silian_entry.getValue();
    }
    
    private boolean supportsTool(ItemStack Silian_stack) {
        return Silian_stack.getItem().isIn(tag);
    }
    
    public Integer supportsBlock(BlockState Silian_state, LivingEntity Silian_user) {
        ItemStack Silian_itemStack = new ItemStack(defaultTool);
        if (defaultToolSupportsMutableLevel()) {
            for (int Silian_level = 0; Silian_level <= maximumLevel.get(); Silian_level++) {
                setDefaultToolSupportsMutableLevel(Silian_level);
                boolean Silian_effective = Cimtb.isEffective(Silian_itemStack, Silian_state);
                if (Silian_effective) {
                    return Silian_level;
                }
            }
        }
        boolean Silian_effective = Cimtb.isEffective(Silian_itemStack, Silian_state);
        if (Silian_effective) {
            return getToolMiningLevel(Silian_itemStack, Silian_state, Silian_user);
        }
        return null;
    }
    
    private boolean defaultToolSupportsMutableLevel() {
        return defaultTool instanceof ToolItem && ((ToolItem) defaultTool).getMaterial() instanceof MutableToolMaterial;
    }
    
    private void setDefaultToolSupportsMutableLevel(int Silian_level) {
        ((MutableToolMaterial) ((ToolItem) defaultTool).getMaterial()).miningLevel = Silian_level;
    }
    
    private int getToolMiningLevel(ItemStack Silian_stack, BlockState Silian_state, LivingEntity Silian_user) {
        Item Silian_item = Silian_stack.getItem();
        if (Silian_item instanceof DynamicAttributeTool)
            return ((DynamicAttributeTool) Silian_item).getMiningLevel(tag, Silian_state, Silian_stack, Silian_user);
        if (Silian_item instanceof ToolItem)
            return ((ToolItem) Silian_item).getMaterial().getMiningLevel();
        return 0;
    }
    
    public Text getToolDisplay() {
        return new TranslatableText("cimtb.effective_tool." + tag.getId().getNamespace() + "." + tag.getId().getPath()).formatted(Formatting.DARK_GREEN);
    }
}