package industries.angelic.visualworkbenchlegacy.network;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import industries.angelic.visualworkbenchlegacy.VisualWorkbenchLegacy;
import industries.angelic.visualworkbenchlegacy.compat.Tables;
import io.netty.buffer.ByteBuf;

public final class DisplayMessage implements IMessage {

    public int dimension, x, y, z, kind;
    public ItemStack[] stacks;

    public DisplayMessage() {}

    public DisplayMessage(TileEntity tile, ItemStack[] stacks) {
        this(
            tile.getWorldObj().provider.dimensionId,
            tile.xCoord,
            tile.yCoord,
            tile.zCoord,
            Tables.packetKind(tile),
            stacks);
    }

    DisplayMessage(int dimension, int x, int y, int z, int kind, ItemStack[] stacks) {
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.kind = kind;
        this.stacks = stacks;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(dimension)
            .writeInt(x)
            .writeInt(y)
            .writeInt(z)
            .writeByte(kind);
        for (ItemStack stack : stacks) {
            int start = buf.writerIndex();
            ByteBufUtils.writeItemStack(buf, stack);
            // A signed short holds compressed stack NBT on 1.7.10. Drop excessive display tags only.
            if (buf.writerIndex() - start > 30000 || buf.writerIndex() > 60000) {
                buf.writerIndex(start);
                ByteBufUtils.writeItemStack(
                    buf,
                    stack == null ? null : new ItemStack(stack.getItem(), 1, stack.getItemDamage()));
            }
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        dimension = buf.readInt();
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
        kind = buf.readUnsignedByte();
        stacks = new ItemStack[10];
        for (int i = 0; i < 10; i++) stacks[i] = ByteBufUtils.readItemStack(buf);
    }

    public boolean empty() {
        for (ItemStack stack : stacks) if (stack != null) return false;
        return true;
    }

    public static final class Handler implements IMessageHandler<DisplayMessage, IMessage> {

        @Override
        public IMessage onMessage(DisplayMessage message, MessageContext context) {
            VisualWorkbenchLegacy.proxy.accept(message);
            return null;
        }
    }
}
