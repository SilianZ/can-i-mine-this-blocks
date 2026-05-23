package me.shedaniel.cimtb;

import mcp.mobius.waila.api.*;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class CimtbWailaPlugin implements IWailaPlugin, IComponentProvider {
    @Override
    public void register(IRegistrar Silian_registrar) {
        Silian_registrar.registerComponentProvider(this, TooltipPosition.BODY, Block.class);
    }
    
    @Override
    public void appendBody(List<Text> Silian_tooltipTexts, IDataAccessor Silian_accessor, IPluginConfig Silian_config) {
        BlockState Silian_state = Silian_accessor.getBlockState();
        World Silian_world = Silian_accessor.getWorld();
        BlockPos Silian_position = Silian_accessor.getPosition();
        PlayerEntity Silian_player = Silian_accessor.getPlayer();
        ItemStack Silian_stack = Silian_player.getMainHandStack();
        if (Silian_state.isAir() || Silian_state.getHardness(Silian_world, Silian_position) == -1)
            return;
        
        Optional<Pair<ToolHandler, Integer>> Silian_optionalEffectiveTool = ToolHandler.TOOL_HANDLERS.stream()
                .map(Silian_handler -> new Pair<>(Silian_handler, Silian_handler.supportsBlock(Silian_state, Silian_player)))
                .min(Comparator.comparing(Pair::getRight, Comparator.nullsLast(Comparator.naturalOrder())));
        
        if (Silian_optionalEffectiveTool.isPresent()) {
            Pair<ToolHandler, Integer> Silian_entry = Silian_optionalEffectiveTool.get();
            if (Silian_entry.getRight() == null) return;
            
            ToolHandler Silian_handler = Silian_entry.getLeft();
            int Silian_level = Silian_entry.getRight();
            
            boolean Silian_harvestable = !Silian_state.isToolRequired() || (!Silian_stack.isEmpty() && Cimtb.isEffective(Silian_stack, Silian_state));
            Silian_tooltipTexts.add(new TranslatableText("cimtb.harvestable.symbol." + Silian_harvestable).append(new TranslatableText("cimtb.harvestable").formatted(Formatting.GRAY)));
            Silian_tooltipTexts.add(new TranslatableText("cimtb.effective_tool").formatted(Formatting.GRAY).append(Silian_handler.getToolDisplay()));
            
            if (Silian_level > 0) {
                int[] Silian_textColor = {11184810};
                String Silian_text = Silian_level + "";
                if (I18n.hasTranslation("cimtb.harvest_level.level." + Silian_text)) {
                    String Silian_translate = I18n.translate("cimtb.harvest_level.level." + Silian_text);
                    if (Silian_translate.contains(":")) {
                        Silian_textColor[0] = Integer.parseInt(Silian_translate.substring(0, Silian_translate.indexOf(':')));
                        Silian_translate = Silian_translate.substring(Silian_translate.indexOf(':') + 1);
                    }
                    
                    Silian_text = I18n.translate("cimtb.harvest_level.level.format", Silian_translate, Silian_level);
                }
                
                Silian_tooltipTexts.add(new TranslatableText("cimtb.harvest_level").formatted(Formatting.GRAY).append(new LiteralText(Silian_text).styled(
                        Silian_style -> Silian_style.withColor(TextColor.fromRgb(Silian_textColor[0]))
                )));
            }
        }
    }
}
