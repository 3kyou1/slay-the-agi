using BaseLib.Abstracts;
using AIMod.AIModCode.Extensions;
using Godot;

namespace AIMod.AIModCode.Character;

public class AIModRelicPool : CustomRelicPoolModel
{
    public override Color LabOutlineColor => AIMod.Color;

    public override string BigEnergyIconPath => "charui/big_energy.png".ImagePath();
    public override string TextEnergyIconPath => "charui/text_energy.png".ImagePath();
}