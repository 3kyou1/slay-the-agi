using BaseLib.Abstracts;
using BaseLib.Extensions;
using BaseLib.Utils;
using AIMod.AIModCode.Character;
using AIMod.AIModCode.Extensions;

namespace AIMod.AIModCode.Potions;

[Pool(typeof(AIModPotionPool))]
public abstract class AIModPotion : CustomPotionModel
{
	public override string? CustomPackedImagePath =>
		$"{Id.Entry.RemovePrefix().ToLowerInvariant()}.png".PotionImagePath();
	public override string? CustomPackedOutlinePath =>
		$"{Id.Entry.RemovePrefix().ToLowerInvariant()}.png".PotionOutlineImagePath();
}