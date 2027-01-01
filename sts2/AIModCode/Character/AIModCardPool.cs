using BaseLib.Abstracts;
using AIMod.AIModCode.Extensions;
using Godot;

namespace AIMod.AIModCode.Character;

public class AIModCardPool : CustomCardPoolModel
{
    public override string Title => AIMod.CharacterId;

    public override string BigEnergyIconPath => "charui/big_energy.png".ImagePath();
    public override string TextEnergyIconPath => "charui/text_energy.png".ImagePath();

    // 腾讯·混元翡翠青主题卡背色调
    public override float H => 0.47f;
    public override float S => 0.85f;
    public override float V => 0.90f;

    public override Color DeckEntryCardColor => new("14B8A6");

    public override bool IsColorless => false;
}
