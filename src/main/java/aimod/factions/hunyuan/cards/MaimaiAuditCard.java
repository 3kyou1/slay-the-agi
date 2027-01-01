package aimod.factions.hunyuan.cards;

import aimod.AIMod;
import aimod.factions.hunyuan.character.HunyuanCharacter;
import aimod.factions.hunyuan.powers.ArmyNavySystemPower;
import aimod.factions.hunyuan.powers.MaimaiAuditPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 罕见统合技能：脉脉查论文（2026.12 全网吃瓜名场面：陆海互查论文双倍触发！）。
 * 本回合所有「被排挤时」特效额外触发 1(2) 次；随后立即各触发 1 次陆军与海军排挤！
 */
public class MaimaiAuditCard extends BaseHunyuanCard {

    public static final String ID = AIMod.makeID("MaimaiAudit");
    private static final String IMG = AIMod.factionImagePath("hunyuan", "cards/skill/maimai_audit.png");

    public MaimaiAuditCard() {
        super(ID, IMG, 1, CardType.SKILL, HunyuanCharacter.Enums.CARD_COLOR, CardRarity.UNCOMMON, CardTarget.SELF, Division.UNIFIED);
        this.baseMagicNumber = 1;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        addToBot(new ApplyPowerAction(p, p, new MaimaiAuditPower(p, this.magicNumber), this.magicNumber));
        // 先挂载加倍状态，再由独立动作按序触发双向排挤
        addToBot(new com.megacrit.cardcrawl.actions.AbstractGameAction() {
            @Override
            public void update() {
                ArmyNavySystemPower.triggerOust(p, Division.NAVY, MaimaiAuditCard.this);
                ArmyNavySystemPower.triggerOust(p, Division.ARMY, MaimaiAuditCard.this);
                this.isDone = true;
            }
        });
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeMagicNumber(1);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new MaimaiAuditCard();
    }
}
