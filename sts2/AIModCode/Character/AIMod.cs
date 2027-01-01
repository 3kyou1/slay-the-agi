using BaseLib.Abstracts;
using BaseLib.Utils.NodeFactories;
using AIMod.AIModCode.Cards;
using AIMod.AIModCode.Extensions;
using AIMod.AIModCode.Relics;
using Godot;
using MegaCrit.Sts2.Core.Entities.Characters;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.Nodes.Combat;

namespace AIMod.AIModCode.Character;

/// <summary>
/// 腾讯 · 混元（Hy）可玩角色（STS2 v2.1 终稿）。
/// 78 HP，陆盾海攻天生偏科 + 真实负面排挤（互相踢出群聊）+ 4 张破局反击牌 + 姚顺雨拆墙整编。
/// </summary>
public class AIMod : PlaceholderCharacterModel
{
    public const string CharacterId = "AIMod";

    public static readonly Color Color = new("14B8A6");

    public override Color NameColor => Color;
    public override CharacterGender Gender => CharacterGender.Neutral;
    public override int StartingHp => 78;

    public override IEnumerable<CardModel> StartingDeck =>
    [
        ModelDb.Card<TimiStrike>(),
        ModelDb.Card<TimiStrike>(),
        ModelDb.Card<TimiStrike>(),
        ModelDb.Card<QqLegacy>(),
        ModelDb.Card<QqLegacy>(),
        ModelDb.Card<QqLegacy>(),
        ModelDb.Card<NavyCharge>(),
        ModelDb.Card<NavyCharge>(),
        ModelDb.Card<CashCow>(),
        ModelDb.Card<QingyunRisingStar>()
    ];

    public override IReadOnlyList<RelicModel> StartingRelics =>
    [
        ModelDb.Relic<ArmyNavyRivalryRelic>()
    ];

    public override CardPoolModel CardPool => ModelDb.CardPool<AIModCardPool>();
    public override RelicPoolModel RelicPool => ModelDb.RelicPool<AIModRelicPool>();
    public override PotionPoolModel PotionPool => ModelDb.PotionPool<AIModPotionPool>();

    public override Control CustomIcon
    {
        get
        {
            var icon = NodeFactory<Control>.CreateFromResource(CustomIconTexturePath);
            icon.SetAnchorsAndOffsetsPreset(Control.LayoutPreset.FullRect);
            return icon;
        }
    }

    public override NCreatureVisuals? CreateCustomVisuals()
        => NodeFactory<NCreatureVisuals>.CreateFromResource("hunyuan_combat_sprite.png".CharacterUiPath());

    public override string CustomCharacterSelectBg => "res://AIMod/scenes/screens/char_select/char_select_bg_hunyuan.tscn";
    public override string CustomMerchantAnimPath => "res://AIMod/scenes/merchant/hunyuan_merchant.tscn";
    public override string CustomRestSiteAnimPath => "res://AIMod/scenes/rest_site/hunyuan_rest_site.tscn";

    public override string CustomIconTexturePath => "character_icon_char_name.png".CharacterUiPath();
    public override string CustomCharacterSelectIconPath => "char_select_char_name.png".CharacterUiPath();
    public override string CustomCharacterSelectLockedIconPath => "char_select_char_name_locked.png".CharacterUiPath();
    public override string CustomMapMarkerPath => "map_marker_char_name.png".CharacterUiPath();
}
