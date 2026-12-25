package me.qiooip.lazarus.modules.mountain.api;

import me.qiooip.lazarus.games.mountain.MountainType;
import org.bukkit.entity.Player;

public interface MountainSelection {

    CreateResult createArea(Player player, MountainType type, MountainApi api);

    enum AreaOutcome {
        SELECTION_STARTED,
        POSITIONS_MISSING,
        OVERLAPPING,
        CLAIM_FAILED,
        CREATED
    }

    final class CreateResult {

        private final AreaOutcome outcome;
        private final int mountainId;

        public CreateResult(AreaOutcome outcome, int mountainId) {
            this.outcome = outcome;
            this.mountainId = mountainId;
        }

        public AreaOutcome getOutcome() {
            return this.outcome;
        }

        public int getMountainId() {
            return this.mountainId;
        }
    }
}
