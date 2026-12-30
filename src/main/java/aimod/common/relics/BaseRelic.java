package aimod.common.relics;

import aimod.common.util.TextureLoader;
import basemod.abstracts.CustomRelic;

/**
 * 所有 AI Mod 遗物的统一基类。
 */
public abstract class BaseRelic extends CustomRelic {

    public BaseRelic(String id, String imgPath, String outlinePath, RelicTier tier, LandingSound sfx) {
        super(id, TextureLoader.getTexture(imgPath), TextureLoader.getTexture(outlinePath), tier, sfx);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }
}
