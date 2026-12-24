package land.potion.core.api;

import land.potion.core.api.rank.Rank;
import land.potion.core.api.tag.Tag;
import org.bukkit.entity.Player;

public class CoreAPI {
    public static CoreAPI getInstance() {
        throw new UnsupportedOperationException();
    }

    public Rank getRank(Player player) {
        throw new UnsupportedOperationException();
    }

    public Tag getTag(Player player) {
        throw new UnsupportedOperationException();
    }
}
