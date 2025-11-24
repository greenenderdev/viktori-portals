package pl.viktori;

import net.minecraft.util.math.BlockPos;

public class Broadcast {
    public static final Broadcast INSTANCE = new Broadcast();

    private Broadcast() {}

    public void logPosition(String message, BlockPos pos) {
        System.out.println(message + " " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
    }

}
