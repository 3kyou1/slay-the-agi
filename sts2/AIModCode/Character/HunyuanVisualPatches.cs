using AIMod.AIModCode.Extensions;
using Godot;
using HarmonyLib;
using MegaCrit.Sts2.Core.Assets;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.Nodes.Screens.CharacterSelect;

namespace AIMod.AIModCode.Character;

/// <summary>
/// 纯 C# 替换选人界面背景（直连 NCharacterSelectScreen._bgContainer）为「混元徽章 + 陆海对打壁纸」！
/// </summary>
[HarmonyPatch(typeof(NCharacterSelectScreen), nameof(NCharacterSelectScreen.SelectCharacter))]
public static class HunyuanSelectBgPatch
{
    private const string BgNodeName = "HunyuanCustomSelectBg";

    [HarmonyPostfix]
    public static void Postfix(NCharacterSelectScreen __instance, CharacterModel characterModel)
    {
        bool isHunyuan = characterModel is AIMod;

        var bgContainer = AccessTools.Field(typeof(NCharacterSelectScreen), "_bgContainer")?.GetValue(__instance) as Control;
        if (bgContainer == null) return;

        // 选中混元时隐藏 _bgContainer 里的原版战士背景节点；切回其他角色时恢复
        foreach (var child in bgContainer.GetChildren())
        {
            if (child.Name != BgNodeName && child is CanvasItem ci)
            {
                ci.Visible = !isHunyuan;
            }
        }

        var existing = bgContainer.GetNodeOrNull<TextureRect>(BgNodeName);
        if (!isHunyuan)
        {
            if (existing != null) existing.Visible = false;
            return;
        }

        if (existing == null)
        {
            var texPath = "char_select_bg_hunyuan.png".CharacterUiPath();
            var tex = PreloadManager.Cache.GetTexture2D(texPath) ?? ResourceLoader.Load<Texture2D>(texPath);
            if (tex == null) return;

            existing = new TextureRect
            {
                Name = BgNodeName,
                Texture = tex,
                ExpandMode = TextureRect.ExpandModeEnum.IgnoreSize,
                StretchMode = TextureRect.StretchModeEnum.KeepAspectCovered,
                MouseFilter = Control.MouseFilterEnum.Ignore
            };
            existing.SetAnchorsAndOffsetsPreset(Control.LayoutPreset.FullRect);
            bgContainer.AddChild(existing);
        }
        bgContainer.MoveChild(existing, bgContainer.GetChildCount() - 1);
        existing.Visible = true;
    }
}
