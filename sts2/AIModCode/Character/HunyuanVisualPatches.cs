using AIMod.AIModCode.Extensions;
using Godot;
using HarmonyLib;
using MegaCrit.Sts2.Core.Assets;
using MegaCrit.Sts2.Core.Models;
using MegaCrit.Sts2.Core.Nodes.Screens.CharacterSelect;

namespace AIMod.AIModCode.Character;

/// <summary>
/// 纯 C# 替换选人界面背景为「混元徽章 + 陆海对打壁纸」，无需 .tscn 即可被 PckPacker 一键打包！
/// </summary>
[HarmonyPatch(typeof(NCharacterSelectScreen), nameof(NCharacterSelectScreen.SelectCharacter))]
public static class HunyuanSelectBgPatch
{
    private const string BgNodeName = "HunyuanCustomSelectBg";

    [HarmonyPostfix]
    public static void Postfix(NCharacterSelectScreen __instance, CharacterModel characterModel)
    {
        bool isHunyuan = characterModel is AIMod;

        // 找到选人界面中的背景容器节点（若找不到则回退到界面根节点）
        Node bgParent = __instance;
        foreach (var child in __instance.GetChildren())
        {
            var n = child.Name.ToString();
            if (n.Contains("Bg", StringComparison.OrdinalIgnoreCase) || n.Contains("Background", StringComparison.OrdinalIgnoreCase))
            {
                bgParent = child;
                break;
            }
        }

        var existing = bgParent.GetNodeOrNull<TextureRect>(BgNodeName);
        if (!isHunyuan)
        {
            if (existing != null) existing.Visible = false;
            return;
        }

        if (existing == null)
        {
            var texPath = "char_select_bg_hunyuan.png".CharacterUiPath();
            var tex = PreloadManager.Cache.GetTexture2D(texPath);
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
            bgParent.AddChild(existing);
            if (bgParent == __instance)
            {
                bgParent.MoveChild(existing, 1);
            }
        }
        existing.Visible = true;
    }
}
