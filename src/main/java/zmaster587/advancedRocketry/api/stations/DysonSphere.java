package zmaster587.advancedRocketry.api.stations;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import zmaster587.advancedRocketry.client.render.planet.DysonSkyRenderer;

import java.util.Arrays;

public class DysonSphere implements IDysonSphere{
    public final static boolean T=true;
    public final static boolean F=false;
    public final static byte[] lengthXFromSize = {16,24,32,40,48};
    public final static byte[] lengthYFromSize = {8,12,16,20,24};
    public static int[] eachNodeRequiredPart = {620,1420,4800,12400,48600};
    //get the minimum level of the dyson sphere node on [size][x][y]
    protected final static byte[][][] minimumDysonSphereNodeLevel
    = new byte[][][] {
            {
                    {-1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1},
                    {-1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1},
                    {-1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1},
                    { 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2},
                    { 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2},
                    {-1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1},
                    {-1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1},
                    {-1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1}
            },
            {
                    {-1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4, 4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3, 3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1},
                    {-1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, 3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1},
                    {-1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1},
                    { 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1, 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1, 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2},
                    {-1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1},
                    {-1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, 3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1},
                    {-1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3, 3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4, 4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1}
            },
            {
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1},
                    {-1, -1, -1, -1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1, -1, -1, -1},
                    {-1, -1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1, -1},
                    {-1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    {-1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1},
                    {-1, -1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1, -1},
                    {-1, -1, -1, -1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1, -1, -1, -1},
                    {-1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
            },
            {
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1},
                    {-1, -1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1, -1},
                    {-1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1},
                    { 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2},
                    {-1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1},
                    {-1, -1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1, -1},
                    {-1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
            },
            {
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1},
                    {-1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1},
                    {-1, -1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1, -1},
                    {-1, -1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1},
                    { 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1,  1},
                    { 2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2},
                    {-1, -1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1},
                    {-1, -1,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2,  2, -1, -1},
                    {-1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1},
                    {-1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3,  3, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4,  4, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
            }                
    };
    public static final int NODE_TYPE_COUNT = 6;
    private static final int GRID_VERSION = 1;

    public static boolean isValidSize(int size) {
        return size >= 0 && size < lengthXFromSize.length;
    }

    public static int gridIndex(int size, int x, int y) {
        return y * lengthXFromSize[size] + x;
    }

    public static byte getMinimumDysonSphereNodeLevel(byte size, int x, int y) {
        if (!isValidSize(size) || x < 0 || y < 0 || x >= lengthXFromSize[size] || y >= lengthYFromSize[size]) return -1;
        return minimumDysonSphereNodeLevel[size][y][x];
    }

    public static boolean isValidBlueprint(byte size, int x, int y, int level, int type) {
        int minimum = getMinimumDysonSphereNodeLevel(size, x, y);
        return minimum > 0 && level >= minimum && level <= 6 && type >= 0 && type < NODE_TYPE_COUNT;
    }

    public NBTTagCompound writeToNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("gridVersion", GRID_VERSION);
        nbt.setInteger("size", size);
        int lengthX = lengthXFromSize[size], lengthY = lengthYFromSize[size];
        int[] progress = new int[lengthX * lengthY], sails = new int[lengthX * lengthY];
        byte[] levels = new byte[progress.length], types = new byte[progress.length];
        for (int y = 0; y < lengthY; y++) {
            int offset = gridIndex(size, 0, y);
            System.arraycopy(nodesBuildingProgress[y], 0, progress, offset, lengthX);
            System.arraycopy(nodesLevel[y], 0, levels, offset, lengthX);
            System.arraycopy(nodesType[y], 0, types, offset, lengthX);
            System.arraycopy(nodesAbsorbedSails[y], 0, sails, offset, lengthX);
        }
        nbt.setIntArray("nodesBuildingProgress", progress);
        nbt.setIntArray("nodesAbsorbedSails", sails);
        nbt.setByteArray("nodesLevel", levels);
        nbt.setByteArray("nodesType", types);
        return nbt;
    }

    public DysonSphere readFromNBT(NBTTagCompound nbt) {
        if (!nbt.hasKey("size", 99)) return null;
        int size = nbt.getInteger("size");
        if (!isValidSize(size)) return null;

        boolean legacy = !nbt.hasKey("gridVersion");
        if (!legacy && nbt.getInteger("gridVersion") != GRID_VERSION) return null;
        int lengthX = lengthXFromSize[size], lengthY = lengthYFromSize[size];
        int cells = lengthX * lengthY;
        int[] progress = nbt.getIntArray("nodesBuildingProgress"), sails = nbt.getIntArray("nodesAbsorbedSails");
        byte[] levels = nbt.getByteArray("nodesLevel"), types = nbt.getByteArray("nodesType");
        if (!legacy && (progress.length != cells || levels.length != cells || types.length != cells)) return null;

        int[] lastWriter = legacy ? legacyLastWriters(size) : null;
        init((byte) size);
        for (int y = 0; y < lengthY; y++) for (int x = 0; x < lengthX; x++) {
            int target = gridIndex(size, x, y);
            int source = legacy ? y * lengthY + x : target;
            if (legacy && (lastWriter[source] != target || source >= levels.length || source >= types.length)) continue;
            if (isValidBlueprint(this.size, x, y, levels[source], types[source])) {
                updateNode(x, y, levels[source], types[source], legacy ? 0 : Math.max(0, progress[source]));
                if (!legacy && sails.length == cells) setAbsorbedSails(x, y, sails[source]);
            }
        }
        return this;
    }

    private static int[] legacyLastWriters(int size) {
        int lengthX = lengthXFromSize[size], lengthY = lengthYFromSize[size];
        int[] writers = new int[lengthX * lengthY];
        Arrays.fill(writers, -1);
        // The original writer visited every coordinate, including invalid cells.
        for (int y = 0; y < lengthY; y++) for (int x = 0; x < lengthX; x++) {
            writers[y * lengthY + x] = gridIndex(size, x, y);
        }
        return writers;
    }

    public int[][] nodesBuildingProgress;
    /** Display-only active sails assigned by the owning engineering ledger; never an inventory. */
    public int[][] nodesAbsorbedSails;
    public byte[][] nodesLevel;
    public byte[][] nodesType;
    public byte size = -1;

    public DysonSphere() {}

    public DysonSphere(byte size) {init(size);}

    public static int getDisplayNodeX(byte size, int x, int y) {
        if (getMinimumDysonSphereNodeLevel(size, x, y) < 1) return -1;
        int index = 0;
        for (int col = 0; col < x; col++) if (getMinimumDysonSphereNodeLevel(size, col, y) > 0) index++;
        return index;
    }

    public static int getValidNodesInARow(byte size, int y) {
        int count = 0;
        for (int x = 0; x < lengthXFromSize[size]; x++) if (minimumDysonSphereNodeLevel[size][y][x] > 0) count++;
        return count;
    }

    public static float getNodeLongitude(byte size, int x, int y) {
        return getDisplayNodeX(size, x, y) * 360f / getValidNodesInARow(size, y);
    }

    /** Move only the two outermost rings 40% of a row step towards the equator. */
    public static float getNodeLatitude(byte size, int row) {
        if (!isValidSize(size) || row < 0 || row >= lengthYFromSize[size]) throw new IllegalArgumentException("Invalid sphere row");
        int rows = lengthYFromSize[size];
        double position = row + 0.5;
        if (row == 0) position += 0.4;
        else if (row == rows - 1) position -= 0.4;
        return (float) (180 * (position / rows - 0.5));
    }

    public int getAbsorbedSails(int x, int y) {return nodesAbsorbedSails[y][x];}
    public void setAbsorbedSails(int x, int y, long count) {nodesAbsorbedSails[y][x] = (int) Math.max(0, Math.min(Integer.MAX_VALUE, count));}

    public void updateNode(int x, int y, int level, int type, int progress) {
        nodesLevel[y][x] = (byte) level;
        nodesType[y][x] = (byte) type;
        nodesBuildingProgress[y][x] = progress;
    }

    public void updateNodeLevel(int x, int y, int level) {nodesLevel[y][x] = (byte) level;}
    public void updateNodeType(int x, int y, int type) {nodesType[y][x] = (byte) type;}
    public void getNodeBuildingProgress(int x, int y, int progress) {nodesBuildingProgress[y][x] = progress;}
    public byte getNodeLevel(int x, int y) {return nodesLevel[y][x];}
    public byte getNodeType(int x, int y) {return nodesType[y][x];}
    public int getNodeBuildingProgress(int x, int y) {return nodesBuildingProgress[y][x];}

    @SideOnly(Side.CLIENT)
    public void draw(int x, int y, float radius, int z, int tilt, float scale, float spacing, float rotation) {
        DysonSkyRenderer.drawSphere(this, x, y, z, radius, tilt, scale, spacing, rotation, false);
    }

    public DysonSphere init(byte size) {
        this.size = size;
        int lengthX = lengthXFromSize[size], lengthY = lengthYFromSize[size];
        nodesBuildingProgress = new int[lengthY][lengthX];
        nodesAbsorbedSails = new int[lengthY][lengthX];
        nodesLevel = new byte[lengthY][lengthX];
        nodesType = new byte[lengthY][lengthX];
        return this;
    }
}
