package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * Boss 遗物 B01：华为昇腾 CloudMatrix 384 超节点。
 * 每回合 +1 能量；免疫「能量上限降低 / 强制加费」封锁（含达里奥芯片禁令）；无法在商店购买遗物。
 */
public class AscendCloudMatrixRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("AscendCloudMatrix");
    private static final String IMG = AIMod.commonImagePath("relics/ascend_cloudmatrix.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/ascend_cloudmatrix.png");

    public AscendCloudMatrixRelic() {
        super(ID, IMG, OUTLINE, RelicTier.BOSS, LandingSound.HEAVY);
    }

    @Override
    public void onEquip() {
        AbstractDungeon.player.energy.energyMaster += 1;
    }

    @Override
    public void onUnequip() {
        AbstractDungeon.player.energy.energyMaster -= 1;
    }

    /**
     * 供 Act 3 达里奥芯片管制与商店补丁查询的免疫标识。
     */
    public static boolean hasChipSanctionImmunity() {
        return AbstractDungeon.player != null && AbstractDungeon.player.hasRelic(ID);
    }
}
