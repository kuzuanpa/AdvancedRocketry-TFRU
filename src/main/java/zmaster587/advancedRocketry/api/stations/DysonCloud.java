package zmaster587.advancedRocketry.api.stations;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import zmaster587.advancedRocketry.client.render.planet.DysonSkyRenderer;

public class DysonCloud implements IDysonSphere {
    private static final String VERSION = "cloudVersion";

    public long count;
    public short yaw, pitch;

    public NBTTagCompound writeToNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger(VERSION, 1);
        nbt.setLong("count", count);
        nbt.setShort("yaw", yaw);
        nbt.setShort("pitch", pitch);
        return nbt;
    }

    public DysonCloud readFromNBT(NBTTagCompound nbt) {
        // Unversioned AR clouds are prototype display data, including the old default of 2048.
        count = nbt.getInteger(VERSION) == 1 ? Math.max(0, nbt.getLong("count")) : 0;
        yaw = nbt.getShort("yaw");
        pitch = nbt.getShort("pitch");
        return this;
    }

    @SideOnly(Side.CLIENT)
    public void draw(int x, int y, float radius, int z, int tilt, float scale, float spacing, float rotation) {
        DysonSkyRenderer.drawCloud(this, x, y, z, radius, tilt, spacing, rotation, false);
    }
}
