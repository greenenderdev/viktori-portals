package pl.viktori;

import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.NotNull;

public record PortalExit(BlockPos position, String portalName) {

    public static final PortalExit EMPTY = new PortalExit();

    private PortalExit() {
        this(null, null);
    }

    public PortalExit(BlockPos position, String portalName) {
        this.position = position;
        this.portalName = portalName != null ? portalName.trim() : null;
    }

    @Override
    public @NotNull String toString() {
        return "%d,%d,%d,%s".formatted(this.position.getX(), this.position.getY(), this.position.getZ(), portalName);
    }

    public static PortalExit fromString(String input) {
        String[] parts = input.split(",");
        if (parts.length != 4) {
            System.err.println("Incorrect portal format: " + input);
            return null;
        }

        try {
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            int z = Integer.parseInt(parts[2]);
            String name = parts[3];

            return new PortalExit(new BlockPos(x, y, z), name);
        } catch (NumberFormatException e) {
            System.out.println("Incorrect coordinates in: " + input);
            return null;
        }
    }
}
