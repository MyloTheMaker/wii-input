package dev.padventure;

import com.mojang.serialization.MapCodec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** What a server needs to know: there's an arcade machine. The game itself runs on each player's own computer. */
public final class Padventure implements ModInitializer {
    public static final String ID = "padventure";
    public static final Logger LOG = LoggerFactory.getLogger("Padventure");
    /** opens the game; the client part puts itself here */
    public static Runnable open = () -> { };
    public static ResourceLocation id(String s) { return ResourceLocation.fromNamespaceAndPath(ID, s); }
    public static final Block ARCADE = new Arcade(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(1.5f).sound(SoundType.WOOD).lightLevel(s -> 9));

    @Override public void onInitialize() {
        Registry.register(BuiltInRegistries.BLOCK, id("arcade"), ARCADE);
        Item i = Registry.register(BuiltInRegistries.ITEM, id("arcade"), new BlockItem(ARCADE, new Item.Properties()));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(e -> e.accept(i));
    }

    public static final class Arcade extends HorizontalDirectionalBlock {
        public static final MapCodec<Arcade> CODEC = simpleCodec(Arcade::new);
        public Arcade(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }
        @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player player, BlockHitResult hit) { if (level.isClientSide) open.run(); return InteractionResult.sidedSuccess(level.isClientSide); }
    }
}
