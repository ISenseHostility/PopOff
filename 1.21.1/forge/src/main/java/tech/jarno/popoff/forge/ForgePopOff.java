package tech.jarno.popoff.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.RegisterEvent;
import tech.jarno.popoff.PopOff;
import tech.jarno.popoff.PopOffCommand;
import tech.jarno.popoff.compat.Compat;
import tech.jarno.popoff.content.PopOffContent;
import tech.jarno.popoff.platform.Platform;

import java.nio.file.Path;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

@Mod(PopOff.MOD_ID)
public class ForgePopOff implements Platform {

    public ForgePopOff(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        PopOff.init(this);
        modBus.addListener(ForgePopOff::register);
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(PopOffContent::registerDispenserBehaviour));
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> PopOffCommand.register(event.getDispatcher()));
        if (FMLEnvironment.dist.isClient()) {
            ForgePopOffClient.init(modBus);
        }
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> PopOffContent.registerBlocks((name, block) -> helper.register(Compat.id(name), block)));
        event.register(Registries.ITEM, helper -> PopOffContent.registerItems((name, item) -> helper.register(Compat.id(name), item)));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> PopOffContent.registerBlockEntities((name, type) -> helper.register(Compat.id(name), type)));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> PopOffContent.registerCreativeTabs((name, tab) -> helper.register(Compat.id(name), tab)));
    }

    @Override
    public Path configFolder() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String mod) {
        return ModList.get().isLoaded(mod);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block[] blocks) {
        return BlockEntityType.Builder.<T>of(factory::apply, blocks).build(null);
    }

    @Override
    public CreativeModeTab.Builder fillCreativeTab(Supplier<List<Item>> items) {
        return CreativeModeTab.builder().displayItems((parameters, output) -> items.get().forEach(output::accept));
    }
}
