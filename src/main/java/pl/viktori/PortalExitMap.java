package pl.viktori;

import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class PortalExitMap {
    public static final PortalExitMap INSTANCE = new PortalExitMap();

    /**
     * Map of Position -> Portal Name
     */
    private final Map<BlockPos, PortalExit> posToExitMap = new HashMap<>();
    private final Map<String, PortalExit> nameToExitMap = new HashMap<>();

    private PortalExitMap() {}

    public void removePortalExit(BlockPos pos) {
        PortalExit portalExit = posToExitMap.remove(pos);
        if (portalExit != null) {
            nameToExitMap.remove(portalExit.portalName());
        }
    }

    public boolean containsPortalExit(BlockPos pos) {
        return posToExitMap.containsKey(pos);
    }

    public Set<String> getAllNames() {
        return nameToExitMap.keySet();
    }

    public Optional<BlockPos> getDestinationForPortalName(String portalName) {
        if (portalName.isEmpty()) {
            return Optional.empty();
        }
        String portalNameTrimmed = portalName.trim();
        return Optional.ofNullable(nameToExitMap.getOrDefault(portalNameTrimmed, PortalExit.EMPTY).position());
    }



    /**
     *
     * @param pos
     * @param portalName
     * @return true, if the exit portal has been changed
     */
    public boolean updatePortalExit(BlockPos pos, String portalName) {
        PortalExit portalExit = new PortalExit(pos, portalName);
        if (!portalExit.equals(posToExitMap.get(pos))) {
            Broadcast.INSTANCE.logPosition("New Portal Exit: " + portalName, pos);
            posToExitMap.put(pos, portalExit);
            nameToExitMap.put(portalName, portalExit);
            return true;
        }
        return false;
    }

    public Set<String> mapToStringSet() {
        return posToExitMap.values().stream()
            .map(Object::toString)
            .collect(Collectors.toSet());
    }

    public void mapFromStringSet(Set<String> portalExits) {
        posToExitMap.clear();
        if (portalExits != null) {
            portalExits.forEach( line -> {
                    PortalExit portalExit = PortalExit.fromString(line);
                    if (portalExit != null) {
                        posToExitMap.put(portalExit.position(), portalExit);
                        nameToExitMap.put(portalExit.portalName(), portalExit);
                    }
                }
            );
        }
    }
}