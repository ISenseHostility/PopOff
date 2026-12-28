package tech.jarno.popoff.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import tech.jarno.popoff.PopOff;
import tech.jarno.popoff.PopOffCommand;
import tech.jarno.popoff.compat.Compat;
import tech.jarno.popoff.content.PopOffContent;
import tech.jarno.popoff.platform.Platform;

import java.nio.file.Path;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

public class FabricPopOff implements ModInitializer, Platform {

    @Override
    public void onInitialize() {
        PopOff.init(this);
        PopOffContent.registerBlocks((name, block) -> Registry.register(BuiltInRegistries.BLOCK, Compat.id(name), block));
        PopOffContent.registerItems((name, item) -> Registry.register(BuiltInRegistries.ITEM, Compat.id(name), item));
        PopOffContent.registerBlockEntities((name, type) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Compat.id(name), type));
        PopOffContent.registerCreativeTabs((name, tab) -> Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Compat.id(name), tab));
        PopOffContent.registerDispenserBehaviour();
        CommandRegistrationCallback.EVENT.register((dispatcher, context, environment) -> PopOffCommand.register(dispatcher));
    }

    @Override
    public Path configFolder() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isModLoaded(String mod) {
        return FabricLoader.getInstance().isModLoaded(mod);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block[] blocks) {
        return FabricBlockEntityTypeBuilder.create(factory::apply, blocks).build();
    }

    @Override
    public CreativeModeTab.Builder fillCreativeTab(Supplier<List<Item>> items) {
        return FabricCreativeModeTab.builder().displayItems((parameters, output) -> items.get().forEach(output::accept));
    }
}
