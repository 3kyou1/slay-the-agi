#!/usr/bin/env python3
"""
Layer 1 QA Auditor for Slay the Spire 2 (AIMod).
Checks:
  1. All C# Card/Power/Relic/Potion/Character classes have exact ZHS & ENG localization keys.
  2. All {VarName} SmartFormat placeholders in card descriptions match C# CanonicalVars.
  3. All required textures exist on disk AND are packed inside AIMod.pck.
  4. No duplicate paths across BaseLib scene auto-conversion properties (prevents RestSite/Merchant crash).
"""
import os, re, json, glob, sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
STS2 = os.path.join(ROOT, "sts2")
CODE = os.path.join(STS2, "AIModCode")
IMG = os.path.join(STS2, "AIMod/images")
PCK_PATH = os.path.join(STS2, ".godot/mono/temp/bin/Debug/AIMod.pck")

errors = []
warnings = []

def slugify(name: str) -> str:
    # Matches STS2 StringHelper.Slugify behavior (including AIMod -> A_I_MOD!)
    out = []
    for i, ch in enumerate(name):
        if i > 0 and ch.isupper():
            prev = name[i - 1]
            nxt = name[i + 1] if i + 1 < len(name) else ""
            if prev.islower() or prev.isdigit() or (prev.isupper() and (nxt.islower() or nxt.isupper() or i == len(name) - 1)):
                out.append("_")
        out.append(ch.upper())
    return "".join(out)

# Verify exact slugify against known STS2 cases
def sts2_entry(cls_name: str) -> str:
    # In STS2 StringHelper.Slugify: PascalCase -> SCREAMING_SNAKE, consecutive capitals split (AIMod -> A_I_MOD, Hy41Flash -> HY41_FLASH, Hunyuan3dWorld -> HUNYUAN3D_WORLD)
    s1 = re.sub(r'([A-Z]+)([A-Z][a-z])', lambda m: "_".join(m.group(1)) + "_" + m.group(2), cls_name)
    s2 = re.sub(r'([a-z0-9])([A-Z])', r'\1_\2', s1)
    return s2.upper()

# Collect C# classes by base type
cards, powers, relics, potions, chars = [], [], [], [], []
class_bodies = {}

for csf in glob.glob(os.path.join(CODE, "**/*.cs"), recursive=True):
    txt = open(csf, encoding="utf-8").read()
    # Split roughly by 'public class '
    parts = re.split(r'(?=public\s+(?:partial\s+)?class\s+)', txt)
    for part in parts:
        m = re.match(r'public\s+(?:partial\s+)?class\s+(\w+)(?:\s*\([^\)]*\))?\s*:\s*([A-Za-z0-9_<>]+)', part)
        if not m:
            continue
        cls, base = m.group(1), m.group(2)
        if "abstract" in part[:80]:
            continue
        class_bodies[cls] = (csf, part)
        if base == "AIModCard":
            cards.append(cls)
        elif base == "AIModPower":
            powers.append(cls)
        elif base in ("AIModRelic", "SharedAiRelic"):
            relics.append(cls)
        elif base == "AIModPotion":
            potions.append(cls)
        elif base in ("PlaceholderCharacterModel", "CustomCharacterModel"):
            chars.append(cls)

print(f"[Layer 1] Discovered C# models -> Cards: {len(cards)}, Powers: {len(powers)}, Relics: {len(relics)}, Potions: {len(potions)}, Chars: {len(chars)}")

# 1. Validate ZHS & ENG JSON parsing and key completeness
for lang in ("zhs", "eng"):
    loc_dir = os.path.join(STS2, "AIMod/localization", lang)
    tables = {}
    for tbl in ("cards", "powers", "relics", "potions", "characters"):
        p = os.path.join(loc_dir, f"{tbl}.json")
        if not os.path.exists(p):
            errors.append(f"[{lang}] Missing localization file: {p}")
            continue
        try:
            tables[tbl] = json.load(open(p, encoding="utf-8"))
        except Exception as e:
            errors.append(f"[{lang}] Invalid JSON in {p}: {e}")
            tables[tbl] = {}

    for cls in cards:
        k = "AIMOD-" + sts2_entry(cls)
        for suffix in (".title", ".description"):
            if k + suffix not in tables["cards"]:
                errors.append(f"[{lang}] cards.json missing key: {k}{suffix} (for {cls})")
        # Check SelectionScreenPrompt usage
        _, body = class_bodies[cls]
        if "SelectionScreenPrompt" in body and (k + ".selectionScreenPrompt") not in tables["cards"]:
            errors.append(f"[{lang}] cards.json missing SelectionScreenPrompt key: {k}.selectionScreenPrompt (used by {cls})")

    for cls in powers:
        k = "AIMOD-" + sts2_entry(cls)
        for suffix in (".title", ".description", ".smartDescription"):
            if k + suffix not in tables["powers"]:
                errors.append(f"[{lang}] powers.json missing key: {k}{suffix} (for {cls})")

    for cls in relics:
        k = "AIMOD-" + sts2_entry(cls)
        for suffix in (".title", ".description", ".flavor"):
            if k + suffix not in tables["relics"]:
                errors.append(f"[{lang}] relics.json missing key: {k}{suffix} (for {cls})")

    for cls in potions:
        k = "AIMOD-" + sts2_entry(cls)
        for suffix in (".title", ".description"):
            if k + suffix not in tables["potions"]:
                errors.append(f"[{lang}] potions.json missing key: {k}{suffix} (for {cls})")

    for cls in chars:
        k = "AIMOD-" + sts2_entry(cls)
        for suffix in (".title", ".description"):
            if k + suffix not in tables["characters"]:
                errors.append(f"[{lang}] characters.json missing key: {k}{suffix} (for {cls})")

    # 2. Validate {VarName} placeholders in cards.json match C# CanonicalVars!
    for cls in cards:
        k = "AIMOD-" + sts2_entry(cls)
        desc = tables["cards"].get(k + ".description", "")
        _, body = class_bodies[cls]
        # Extract declared var names from CanonicalVars
        declared = set()
        if "new DamageVar(" in body: declared.add("Damage")
        if "new BlockVar(" in body: declared.add("Block")
        if "new CardsVar(" in body: declared.add("Cards")
        if "new GoldVar(" in body: declared.add("Gold")
        if "new EnergyVar(" in body: declared.add("Energy")
        for m in re.finditer(r'new\s+PowerVar<(\w+)>\s*\(', body):
            declared.add(m.group(1))
        for m in re.finditer(r'new\s+DynamicVar\s*\(\s*"([^"]+)"', body):
            declared.add(m.group(1))
        # Parse placeholders like {Damage:diff()}, {Energy:energyIcons()}, {StrengthPower}
        for ph in re.findall(r'\{([A-Za-z0-9_]+)(?::[^}]*)?\}', desc):
            if ph not in declared:
                errors.append(f"[{lang}] Card {cls} description references '{{{ph}}}' but CanonicalVars only declares {sorted(declared)}")

# 3. Validate all textures exist on disk (and check PCK binary if present)
pck_bytes = open(PCK_PATH, "rb").read() if os.path.exists(PCK_PATH) else b""
required_rel_paths = []
for cls in cards:
    fn = sts2_entry(cls).lower() + ".png"
    required_rel_paths.append(f"AIMod/images/card_portraits/{fn}")
    required_rel_paths.append(f"AIMod/images/card_portraits/big/{fn}")
for cls in powers:
    fn = sts2_entry(cls).lower() + ".png"
    required_rel_paths.append(f"AIMod/images/powers/{fn}")
    required_rel_paths.append(f"AIMod/images/powers/big/{fn}")
for cls in relics:
    fn = sts2_entry(cls).lower()
    required_rel_paths.append(f"AIMod/images/relics/{fn}.png")
    required_rel_paths.append(f"AIMod/images/relics/big/{fn}.png")
    required_rel_paths.append(f"AIMod/images/relics/{fn}_outline.png")
for cls in potions:
    fn = sts2_entry(cls).lower() + ".png"
    required_rel_paths.append(f"AIMod/images/potions/{fn}")
    required_rel_paths.append(f"AIMod/images/potions/outline/{fn}")

for rp in required_rel_paths:
    full = os.path.join(STS2, rp)
    if not os.path.exists(full):
        errors.append(f"Missing texture on disk: {rp}")
    elif pck_bytes and rp.encode("utf-8") not in pck_bytes:
        warnings.append(f"Texture not yet packed in AIMod.pck (rebuild needed): {rp}")

# 4. BaseLib Scene Auto-Conversion Collision Check (catches RestSite/Merchant overwrite bug!)
for cls in chars:
    _, body = class_bodies[cls]
    scene_props = {}
    for prop in ("CustomVisualPath", "CustomRestSiteAnimPath", "CustomMerchantAnimPath", "CustomCharacterSelectBg", "CustomEnergyCounterPath"):
        m = re.search(rf'{prop}\s*=>\s*([^;]+);', body)
        if m:
            expr = m.group(1).strip()
            if expr in scene_props.values():
                other = [k for k, v in scene_props.items() if v == expr][0]
                errors.append(f"[BaseLib Scene Collision] {cls}.{prop} shares path '{expr}' with {other} — this will crash NRestSiteCharacter/NMerchantCharacter!")
            scene_props[prop] = expr

# 5. Check for null-target warnings in single-target attack cards
for cls in cards:
    _, body = class_bodies[cls]
    if ".Targeting(cardPlay.Target)" in body and "cardPlay.Target!" not in body:
        warnings.append(f"Nullable warning in {cls}: use cardPlay.Target! (or null guard)")

print(f"\n[Layer 1] Checked {len(required_rel_paths)} image assets, {len(cards)} cards, {len(relics)} relics, {len(potions)} potions, {len(powers)} powers.")
if warnings:
    print(f"[Layer 1] WARNINGS ({len(warnings)}):")
    for w in warnings[:20]:
        print("  WARN:", w)
if errors:
    print(f"[Layer 1] ERRORS ({len(errors)}):")
    for e in errors:
        print("  ERR: ", e)
    sys.exit(1)
else:
    print("[Layer 1] PASSED WITH 0 ERRORS!")
