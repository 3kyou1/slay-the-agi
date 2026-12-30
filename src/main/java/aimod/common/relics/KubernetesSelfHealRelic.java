package aimod.common.relics;

import aimod.AIMod;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 稀有遗物 R10：Kubernetes（K8s 故障自愈重启）。
 * 受到致命伤时免死并立刻拉起新 Pod 回复至 30% 最大生命（整局触发 1 次）。
 */
public class KubernetesSelfHealRelic extends BaseRelic {

    public static final String ID = AIMod.makeID("KubernetesSelfHeal");
    private static final String IMG = AIMod.commonImagePath("relics/kubernetes_self_heal.png");
    private static final String OUTLINE = AIMod.commonImagePath("relics/outline/kubernetes_self_heal.png");

    public KubernetesSelfHealRelic() {
        super(ID, IMG, OUTLINE, RelicTier.RARE, LandingSound.HEAVY);
    }

    @Override
    public int onLoseHpLast(int damageAmount) {
        if (!usedUp && damageAmount >= AbstractDungeon.player.currentHealth) {
            usedUp = true;
            setCounter(-2);
            grayscale = true;
            flash();
            addToTop(new RelicAboveCreatureAction(AbstractDungeon.player, this));
            int healTarget = Math.max(1, (int) Math.ceil(AbstractDungeon.player.maxHealth * 0.30f));
            AbstractDungeon.player.currentHealth = 0;
            AbstractDungeon.player.heal(healTarget, true);
            return 0;
        }
        return damageAmount;
    }
}
