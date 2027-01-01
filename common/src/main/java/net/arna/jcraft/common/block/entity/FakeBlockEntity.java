package net.arna.jcraft.common.block.entity;

import lombok.Getter;
import lombok.NonNull;
import net.arna.jcraft.api.registry.JBlockEntityTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FakeBlockEntity extends BlockEntity {

    public static final BlockState DEFAULT_FAKE_STATE = Blocks.BEDROCK.defaultBlockState();

    @Getter
    protected BlockState fakeState = DEFAULT_FAKE_STATE;

    public FakeBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(JBlockEntityTypeRegistry.FAKE_BLOCK.get(), pos, blockState);
    }

    public void setFakeState(final BlockState fakeState) {
        this.fakeState = fakeState;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(final @NonNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("FakeState", NbtUtils.writeBlockState(fakeState));
    }

    @Override
    public void load(final @NonNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("FakeState")) {
            fakeState = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("FakeState"));
        }
    }

    @NonNull
    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

        @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

}
