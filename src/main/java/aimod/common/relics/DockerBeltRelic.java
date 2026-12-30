package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.potions.PotionSlot;

/**
 * 普通遗物 C06：Docker 容器腰带。
 * 药水栏位 +2，拾取时随机获赠 1 瓶药水。
 */
public class DockerBeltRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("DockerBelt");
    private static final String IMG = AIMod.commonImagePath("relics/docker_belt.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/docker_belt.png");

    public DockerBeltRelic() {
        super(ID, IMG, OUTLINE, RelicTier.COMMON, LandingSound.FLAT);
    }

    @Override
    public void onEquip() {
        AbstractDungeon.player.potionSlots += 2;
        AbstractDungeon.player.potions.add(new PotionSlot(AbstractDungeon.player.potionSlots - 2));
        AbstractDungeon.player.potions.add(new PotionSlot(AbstractDungeon.player.potionSlots - 1));
        AbstractDungeon.player.obtainPotion(AbstractDungeon.returnRandomPotion(true));
    }
}
