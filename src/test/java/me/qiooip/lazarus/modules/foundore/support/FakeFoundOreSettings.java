package me.qiooip.lazarus.modules.foundore.support;

import me.qiooip.lazarus.modules.foundore.api.FoundOreSettings;

import java.util.ArrayList;
import java.util.List;

public final class FakeFoundOreSettings implements FoundOreSettings {

    public boolean enabled = true;
    public List<int[]> relatives = createDefaultRelatives();

    private static List<int[]> createDefaultRelatives() {
        List<int[]> faces = new ArrayList<>();
        for(int x = -1; x <= 1; x++) {
            for(int y = -1; y <= 1; y++) {
                for(int z = -1; z <= 1; z++) {
                    faces.add(new int[]{x, y, z});
                }
            }
        }
        return faces;
    }

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public List<int[]> blockRelatives() {
        return this.relatives;
    }
}
