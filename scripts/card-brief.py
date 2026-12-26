#!/usr/bin/env python3
"""VTES Engine local card catalog cache and developer brief CLI.

Provides fast, offline card analysis backed by a cached copy of KRCG's
``vtes.json`` (stored in ``.cache/vtes.json``) cross-referenced against
``StandardCards*.java``, ``precon-decks.json``, and unit tests.

Usage examples:
    python3 scripts/card-brief.py refresh
    python3 scripts/card-brief.py brief 102253 102260 "Anarch Revolt"
    python3 scripts/card-brief.py deck V5C:PTz --brief
    python3 scripts/card-brief.py deck SV5
    python3 scripts/card-brief.py find-vampires --clan Tzimisce --group 6 --disc ani,pro
    python3 scripts/card-brief.py status --decks
"""

from __future__ import annotations

import argparse
import glob
import json
import os
import re
import sys
import urllib.request
from collections import Counter, defaultdict
from pathlib import Path
from typing import Any

REPO_ROOT = Path(__file__).resolve().parent.parent
CACHE_FILE = REPO_ROOT / ".cache" / "vtes.json"
KRCG_URL = "https://static.krcg.org/data/vtes.json"
CARDS_DIR = REPO_ROOT / "vtes-engine" / "src" / "main" / "java" / "net" / "vekn" / "vtes" / "cards"
TESTS_DIR = REPO_ROOT / "vtes-engine" / "src" / "test" / "java" / "net" / "vekn" / "vtes"
PRECONS_FILE = (
    REPO_ROOT / "vtes-backend" / "src" / "main" / "resources" / "net" / "vekn" / "vtes" / "backend" / "precon-decks.json"
)
TWO_PLAYER_FILE = (
    REPO_ROOT / "vtes-engine" / "src" / "main" / "resources" / "net" / "vekn" / "vtes" / "decks" / "two-player-allowed-cards.txt"
)
SUMMARY_MD = REPO_ROOT / "docs" / "card-game-actions-summary.md"

# Signals indicating a library card has meaningful runtime behavior beyond a stub.
LIB_IMPLEMENTED_SIGNALS = (
    ".evaluate(",
    ".resolveAction(",
    ".action(ActionDefinition",
    ".action(StandardGameActions.",
    ".modifier(ActionEffectDefinition",
    ".modifier(StandardGameActions.",
    ".reaction(ActionEffectDefinition",
    ".reaction(StandardGameActions.",
    ".combat(CombatEffectDefinition",
    ".combat(StandardGameActions.",
    ".combat(limitedAdditionalStrikeEffect",
    ".combat(rageOfApedemakEffect",
    ".political(ReferendumDefinition",
    ".political(StandardGameActions.",
    ".weapon(",
    ".attributeEffect(",
    ".disciplineMasterEffects(",
    ".trigger(",
    ".providedGameAction(",
    ".costModifier(",
    ".alternateCostSource(",
    ".titleContestCostModifier(",
    ".crossTableBlockPredicate(",
    ".combatEffect(",
    "StandardGameActions.disciplineMaster(",
    "StandardGameActions.clanHuntingGroundPlay(",
    "StandardGameActions.huntingGroundPlay(",
    "StandardGameActions.locationPlay(",
    "StandardGameActions.charismaPlay(",
    "StandardGameActions.archetypeMaster(",
    "StandardGameActions.bloodDollPlay(",
    "StandardGameActions.vesselPlay(",
    "StandardGameActions.suddenReversal(",
    "StandardGameActions.wash(",
    "StandardGameActions.minionsTap(",
    "StandardGameActions.effectiveManagement(",
    "StandardGameActions.dreamsOfTheSphinxPlay(",
    "StandardGameActions.gameAction(",
    ".gameAction(StandardGameActions.",
)

CRYPT_SPECIAL_SIGNALS = (
    ".providedGameAction(",
    ".gameAction(",
    ".trigger(",
    ".attributeEffect(",
    ".combatEffect(",
    ".weapon(",
    ".costModifier(",
    ".alternateCostSource(",
    ".titleContestCostModifier(",
    ".crossTableBlockPredicate(",
    ".recyclePlayedActionToLibrary(",
    ".recycleCancelledCardName(",
    ".bleed(",
    ".strength(",
    ".stealth(",
    ".intercept(",
    ".blackHand(",
    ".seraph(",
    ".infernal(",
    ".redList(",
    ".sterile(",
    ".aggravatedDamageAgainstClan(",
)

# Heuristic keyword -> engine primitive suggestions for quick card analysis.
PRIMITIVE_HINTS: list[tuple[str, str]] = [
    (r"\btrifle\b", "CardBuilder.trifle() (auto-refunds 1 master action in GameEventHandler)"),
    (r"\bhunting ground\b", "CardBuilder.huntingGround() + StandardGameActions.clanHuntingGroundPlay(...) + huntingGroundGainBlood(...)"),
    (r"\bunique location\b", "CardBuilder.unique().location() + StandardGameActions.locationPlay(poolCost, req)"),
    (r"\bfrenzy\b", "CardBuilder.frenzy() / GameWindow.CANCEL_WINDOW (see Meditative Grove 102252, Rage of Apedemak 102336)"),
    (r"\benter combat\b", "ActionDefinition.enterCombat().resolveAction(StandardGameActions::resolveEnterCombatAction) + CombatCarryoverSpec"),
    (r"\bmaneuver\b", "ManeuverGrant.builder(...).direction(CombatRangeDirection.*).usage(CombatGrantUsage.*)"),
    (r"\bpress\b", "PressGrant.builder(...).direction(PressDirection.*).usage(CombatGrantUsage.*)"),
    (r"strike:\s*combat ends", "StrikeKind.COMBAT_ENDS / CombatEffectDefinition.forbidsStrike(...) (see Hunter's Mark 102228)"),
    (r"\badditional strike\b", "LibraryCombatHelpers.limitedAdditionalStrikeEffect() / CombatView.addLimitedAdditionalStrike"),
    (r"\bprevent\b.*\bdamage\b|\bdamage\b.*\bprevent", "CombatEffectDefinition.damagePrevention(...) / CombatStep.DAMAGE_RESOLUTION"),
    (r"\baggravated\b", "DamageType.AGGRAVATED (combat) or StandardGameActions.applyNonCombatAggravatedDamage (non-combat)"),
    (r"\bweapon\b", "WeaponDefinition.builder(...) + StrikeDefinition.fixedDamage / handStrikeBonus"),
    (r"\bdiscard\b", "StandardGameActions.discardCardFromHandWithoutDraw(...) or PlayerView.discardCard(...)"),
    (r"\banimal retainer\b", "StandardGameActions.eligibleAnimalRetainersInHand(...) (see Biothaumaturgic Experiment 100162)"),
    (r"\bleave\b.*\bready region\b|\benter torpor\b", "TriggerType.MINION_ENTER_TORPOR / GameEventHandler.handleChangeMinionRegion (see Fame 100698, Priority Contract 101487)"),
    (r"\bunlock\b|\buntap\b", "Attributes.LOCKED = false (see Rutor's Hand 101664, Freak Drive 100788)"),
    (r"\block this card\b|\block to\b", "provider.set(Attributes.LOCKED, true) + !provider.optionalBoolean(Attributes.LOCKED, false)"),
    (r"\b\+?\d+\s+intercept\b", "ActionEffectDefinition.reaction().delta(Attributes.INTERCEPT, N, ...) (see Market Square 101171)"),
    (r"\b\+?\d+\s+stealth\b", "ActionEffectDefinition.modifier().delta(Attributes.STEALTH, N, ...) or ActionDefinition.baseStealth(N)"),
    (r"\b\+?\d+\s+bleed\b", "ActionEffectDefinition.modifier().delta(Attributes.BLEED_AMOUNT, N, ...) (note: use .use() for multi-copy in-play masters)"),
    (r"\b\+?\d+\s+strength\b", "CardBuilder.attributeEffect(Attributes.STRENGTH, N) or CombatEffectDefinition strength delta"),
    (r"\breferendum\b|\bvotes?\b|\bballots?\b", "ReferendumDefinition.builder(...) + ReferendumView"),
    (r"\bcancel\b.*\bas\b.*\bplayed\b", "GameWindow.CANCEL_WINDOW + hasPriority() + actionView.cancelParent()"),
    (r"\bminion you control\b|\bvampire you control\b", "EntityChoiceArgument on Attributes.TARGET_MINION filtering controllerId"),
    (r"\bburn option\b", "CardBuilder.burnOption()"),
    (r"\bdo not replace until\b", "Delayed replacement via Attributes.DELAYED_REPLACEMENTS / DELAYED_ACTION_REPLACEMENTS"),
]


def refresh_cache() -> None:
    """Download latest vtes.json from KRCG into .cache/vtes.json."""
    CACHE_FILE.parent.mkdir(parents=True, exist_ok=True)
    tmp = CACHE_FILE.with_suffix(".json.tmp")
    print(f"Downloading {KRCG_URL} -> {CACHE_FILE.relative_to(REPO_ROOT)} ...")
    req = urllib.request.Request(KRCG_URL, headers={"User-Agent": "vtes-engine-card-brief/1.0"})
    with urllib.request.urlopen(req, timeout=60) as resp, open(tmp, "wb") as out:
        out.write(resp.read())
    tmp.replace(CACHE_FILE)
    size_mb = CACHE_FILE.stat().st_size / (1024 * 1024)
    with open(CACHE_FILE, encoding="utf-8") as f:
        count = len(json.load(f))
    print(f"Cached {count} cards ({size_mb:.2f} MB) at {CACHE_FILE.relative_to(REPO_ROOT)}.")


def load_krcg() -> tuple[dict[str, dict[str, Any]], dict[str, str]]:
    """Load KRCG card catalog indexed by string ID and lowercase name."""
    if not CACHE_FILE.exists():
        print(
            f"Error: Local cache {CACHE_FILE.relative_to(REPO_ROOT)} not found.\n"
            f"Run: python3 scripts/card-brief.py refresh",
            file=sys.stderr,
        )
        sys.exit(1)
    with open(CACHE_FILE, encoding="utf-8") as f:
        data = json.load(f)
    by_id: dict[str, dict[str, Any]] = {}
    by_name: dict[str, str] = {}
    for entry in data:
        cid = str(entry["id"])
        by_id[cid] = entry
        for key in ("printed_name", "_name", "name"):
            val = entry.get(key)
            if val:
                by_name.setdefault(val.lower(), cid)
        for v in entry.get("name_variants", []):
            if isinstance(v, str):
                by_name.setdefault(v.lower(), cid)
            elif isinstance(v, dict):
                for sub in v.values():
                    if isinstance(sub, str):
                        by_name.setdefault(sub.lower(), cid)
    return by_id, by_name


def _load_vanilla_crypt_ids() -> set[str]:
    """Identify crypt vampires whose KRCG text has no rules beyond sect, title, and implemented keywords."""
    if not CACHE_FILE.exists():
        return set()
    by_id, _ = load_krcg()
    vanilla: set[str] = set()
    kw_patterns = (
        r"Scarce\.?",
        r"Sterile\.?",
        r"Infernal\.?",
        r"Red List\.?",
        r"Black Hand\.?",
        r"Seraph\.?",
        r"Blood Cursed\.?",
        r"Flight\s*\[FLIGHT\]\.?",
        r"[+-]\d+\s+(?:bleed|strength|stealth|intercept)\.?",
        r"Merged\.?",
        r"Advanced,[^.]*cannot be played[^.]*\.",
        r"Once per game[^.]*merge[^.]*\.",
    )
    for cid, card in by_id.items():
        if "Vampire" not in card.get("types", []):
            continue
        txt = re.sub(r"\s+", " ", (card.get("text") or "").strip())
        rem = re.sub(
            r"^(Camarilla|Sabbat|Independent|Anarch|Laibon)"
            r"(\s+(?:[A-Za-z' ]{2,20}\s+)?(prince|archbishop|justicar|cardinal|primogen|priscus|baron|magaji|regent|inner circle|bishop|templar)(\s+of\s+[^.:]+)?)?[:.]\s*",
            "",
            txt,
            flags=re.I,
        )
        for pat in kw_patterns:
            rem = re.sub(pat, "", rem, flags=re.I)
        rem = re.sub(r"\s+", " ", rem).strip()
        if not rem or rem == ".":
            vanilla.add(cid)
    return vanilla


def _load_well_known_card_constants() -> dict[str, str]:
    """Load public string card ID constants from WellKnownCards.java."""
    consts: dict[str, str] = {}
    wk = CARDS_DIR / "WellKnownCards.java"
    if wk.exists():
        txt = wk.read_text(encoding="utf-8")
        for m in re.finditer(r'public\s+static\s+final\s+String\s+([A-Z0-9_]+)\s*=\s*"(\d{6})"', txt):
            consts[f"WellKnownCards.{m.group(1)}"] = m.group(2)
            consts[m.group(1)] = m.group(2)
    return consts


def parse_java_cards() -> dict[str, dict[str, Any]]:
    """Parse all CryptCards*.java and library category shards to locate each card's file, line, snippet, and status."""
    partial_doc_ids = _load_partial_allies_from_docs()
    vanilla_crypt_ids = _load_vanilla_crypt_ids()
    well_known = _load_well_known_card_constants()
    cards: dict[str, dict[str, Any]] = {}
    pattern = re.compile(
        r'add\(cards,\s*([A-Za-z_]\w*(?:\.[A-Za-z_]\w*)*)\(\s*(?:"(\d{6})"|((?:WellKnownCards\.)?[A-Z][A-Z0-9_]+))'
    )
    const_pattern = re.compile(r'static\s+final\s+String\s+([A-Z][A-Z0-9_]+)\s*=\s*"(\d{6})"')

    shard_paths = sorted(
        glob.glob(str(CARDS_DIR / "crypt" / "CryptCards*.java"))
        + glob.glob(str(CARDS_DIR / "library" / "LibraryCards*.java"))
        + glob.glob(str(CARDS_DIR / "library" / "**" / "*.java"), recursive=True)
    )
    # Deduplicate while preserving deterministic order
    seen_paths: set[str] = set()
    unique_paths: list[str] = []
    for path in shard_paths:
        if path not in seen_paths:
            seen_paths.add(path)
            unique_paths.append(path)

    for path in unique_paths:
        p = Path(path)
        rel = str(p.relative_to(REPO_ROOT))
        fname = p.name
        text = p.read_text(encoding="utf-8")
        local_consts = dict(well_known)
        for cm in const_pattern.finditer(text):
            local_consts[cm.group(1)] = cm.group(2)

        matches = list(pattern.finditer(text))
        for i, m in enumerate(matches):
            callee = m.group(1)
            cid = m.group(2) or local_consts.get(m.group(3) or "")
            if not cid:
                continue
            start = m.start()
            end = matches[i + 1].start() if i + 1 < len(matches) else len(text)
            snippet = _trim_statement(text[start:end])
            line_no = text.count("\n", 0, start) + 1
            is_crypt = p.parent.name == "crypt"
            name_m = re.search(r'\.name\("((?:\\.|[^"\\])*)"\)', snippet)
            java_name = bytes(name_m.group(1), "utf-8").decode("unicode_escape") if name_m else cid
            type_m = re.search(r'\.type\("([^"]+)"\)', snippet)
            card_type = type_m.group(1) if type_m else ""
            clan_m = re.search(r'\.clan\("([^"]+)"\)', snippet)
            clan = clan_m.group(1) if clan_m else ""
            group_m = re.search(r'\.group\((\d+)\)', snippet)
            group = group_m.group(1) if group_m else ""
            cap_m = re.search(r'\.capacity\((\d+)\)', snippet)
            cap = int(cap_m.group(1)) if cap_m else 0
            disc_m = re.search(r'\.disciplines\("([^"]+)"\)', snippet)
            discs = disc_m.group(1) if disc_m else ""
            sect_m = re.search(r'\.sect\(Sect\.([A-Z_]+)\)', snippet)
            sect = sect_m.group(1) if sect_m else ""

            status = _classify_card(cid, fname, is_crypt, snippet, partial_doc_ids, vanilla_crypt_ids, callee)
            cards[cid] = {
                "id": cid,
                "name": java_name,
                "type": card_type,
                "clan": clan,
                "sect": sect,
                "group": group,
                "capacity": cap,
                "disciplines": discs,
                "is_crypt": is_crypt,
                "file": fname,
                "rel_path": rel,
                "line": line_no,
                "snippet": snippet,
                "status": status,
            }
    return cards


def _trim_statement(chunk: str) -> str:
    depth = 0
    in_str = False
    esc = False
    for idx, ch in enumerate(chunk):
        if in_str:
            if esc:
                esc = False
            elif ch == "\\":
                esc = True
            elif ch == '"':
                in_str = False
        else:
            if ch == '"':
                in_str = True
            elif ch == "(":
                depth += 1
            elif ch == ")":
                depth -= 1
                if depth == 0:
                    return chunk[: idx + 1]
    return chunk.strip()


def _load_partial_allies_from_docs() -> set[str]:
    """Identify allies still flagged Partial (generic recruit only) from docs summary."""
    partials: set[str] = set()
    upgraded = {"100904", "102065"}  # Heart of the City, Underbridge Stray
    if not SUMMARY_MD.exists():
        return partials
    with open(SUMMARY_MD, encoding="utf-8") as f:
        for line in f:
            if re.match(r"^\|\s*`\d+`\s*\|", line.strip()):
                parts = [p.strip() for p in line.strip().strip("|").split("|")]
                cid = parts[0].strip("`")
                st = parts[-1].replace("**", "").strip()
                if st == "Partial" and cid not in upgraded:
                    partials.add(cid)
    return partials


def _classify_card(
    cid: str,
    fname: str,
    is_crypt: bool,
    snippet: str,
    partial_doc_ids: set[str],
    vanilla_crypt_ids: set[str],
    callee: str = "",
) -> str:
    if is_crypt:
        has_special = any(sig in snippet for sig in CRYPT_SPECIAL_SIGNALS)
        if has_special:
            return "Crypt (Special)"
        if cid in vanilla_crypt_ids:
            return "Crypt (Vanilla)"
        return "Crypt (Base Only)"
    if callee and callee != "CardBuilder.create":
        return "Finished"
    if cid in partial_doc_ids and not is_crypt:
        # If bespoke providedGameAction/trigger/combatEffect/Factories was added later, consider it Finished
        if (
            ".providedGameAction(" in snippet
            or ".combatEffect(" in snippet
            or ".weapon(" in snippet
            or re.search(r"\b[A-Z]\w*(?:Factories|Helpers\w*)\.", snippet)
        ):
            return "Finished"
        return "Partial"
    if any(sig in snippet for sig in LIB_IMPLEMENTED_SIGNALS):
        return "Finished"
    if re.search(r"\.(?:combat|action|modifier|reaction|political)\([^)]", snippet):
        return "Finished"
    if re.search(r"\b[A-Z]\w*(?:Factories|Helpers\w*)\.", snippet):
        return "Finished"
    return "Unfinished (Stub)"


def scan_test_references() -> dict[str, list[str]]:
    """Map card IDs to sorted list of test class names referencing them."""
    refs: dict[str, set[str]] = defaultdict(set)
    for dirpath, _, filenames in os.walk(TESTS_DIR):
        for fn in filenames:
            if not fn.endswith(".java"):
                continue
            txt = (Path(dirpath) / fn).read_text(encoding="utf-8")
            for cid in set(re.findall(r'"([12]0\d{4})"', txt)):
                refs[cid].add(fn.removesuffix(".java"))
    return {cid: sorted(names) for cid, names in refs.items()}


def detect_primitives(text: str) -> list[str]:
    """Suggest existing engine primitives based on KRCG card text."""
    lower = text.lower()
    hints = []
    for pat, hint in PRIMITIVE_HINTS:
        if re.search(pat, lower):
            hints.append(hint)
    return hints


def resolve_query(query: str, by_id: dict[str, dict[str, Any]], by_name: dict[str, str]) -> str | None:
    """Resolve a card ID or exact/substring card name to a card ID."""
    q = query.strip()
    if q in by_id:
        return q
    low = q.lower()
    if low in by_name:
        return by_name[low]
    # Substring fallback
    matches = [cid for name, cid in by_name.items() if low in name]
    unique_matches = sorted(set(matches))
    if len(unique_matches) == 1:
        return unique_matches[0]
    if len(unique_matches) > 1:
        print(f"Ambiguous query '{query}' matches {len(unique_matches)} cards:", file=sys.stderr)
        for cid in unique_matches[:8]:
            print(f"  {cid}: {by_id[cid].get('printed_name')}", file=sys.stderr)
        return None
    print(f"Card not found: '{query}'", file=sys.stderr)
    return None


def print_card_brief(
    cid: str,
    krcg: dict[str, Any] | None,
    java_info: dict[str, Any] | None,
    test_refs: list[str],
    show_rulings: bool = True,
    show_stub: bool = True,
) -> None:
    """Print a structured developer brief for a single card."""
    name = (krcg.get("printed_name") if krcg else None) or (java_info["name"] if java_info else cid)
    types = ", ".join(krcg.get("types", [])) if krcg else (java_info["type"] if java_info else "")
    status = java_info["status"] if java_info else "NOT IN StandardCards"

    print("=" * 78)
    print(f"[{cid}] {name}  |  {types}  |  Status: {status}")

    meta = []
    if krcg:
        if krcg.get("clan_requirement"):
            meta.append("Clan: " + "/".join(krcg["clan_requirement"]))
        disc_req = krcg.get("discipline_requirement")
        if isinstance(disc_req, dict) and disc_req.get("disciplines"):
            discs_str = " ".join(disc_req["disciplines"])
            req_type = disc_req.get("type", "")
            meta.append(f"Disc: {discs_str}" + (f" ({req_type})" if req_type and req_type != "Mono" else ""))
        elif isinstance(disc_req, list) and disc_req:
            meta.append("Disc: " + " ".join(disc_req))
        if krcg.get("path_requirement"):
            meta.append("Path: " + "/".join(krcg["path_requirement"]))
        cost = krcg.get("cost")
        if isinstance(cost, dict) and cost.get("value") is not None:
            meta.append(f"Cost: {cost['value']} {cost.get('type', '')}".strip())
        elif cost:
            meta.append("Cost: " + str(cost))
        if krcg.get("trifle"):
            meta.append("Trifle")
        if krcg.get("burn_option"):
            meta.append("Burn Option")
        if krcg.get("banned"):
            meta.append("BANNED")
    if meta:
        print("Meta: " + " | ".join(meta))

    if java_info:
        print(f"Code: {java_info['rel_path']}:{java_info['line']}")
    if test_refs:
        print("Tests: " + ", ".join(test_refs))

    text = (krcg.get("text") or "").strip() if krcg else ""
    if text:
        print("\n--- Official KRCG Text ---")
        print(text)

    if show_rulings and krcg and krcg.get("rulings"):
        print("\n--- Rulings ---")
        for r in krcg["rulings"][:6]:
            r_text = r.get("text", str(r)) if isinstance(r, dict) else str(r)
            print(f"  * {r_text}")

    hints = detect_primitives(text)
    if hints:
        print("\n--- Suggested Engine Primitives ---")
        for h in hints:
            print(f"  - {h}")

    if show_stub and java_info:
        print("\n--- Current Java Definition ---")
        print(java_info["snippet"])


def cmd_brief(args: argparse.Namespace) -> None:
    by_id, by_name = load_krcg()
    java_cards = parse_java_cards()
    test_refs = scan_test_references()
    for q in args.queries:
        cid = resolve_query(q, by_id, by_name)
        if cid is None:
            continue
        print_card_brief(
            cid,
            by_id.get(cid),
            java_cards.get(cid),
            test_refs.get(cid, []),
            show_rulings=not args.no_rulings,
            show_stub=not args.no_stub,
        )


def cmd_deck(args: argparse.Namespace) -> None:
    by_id, _ = load_krcg()
    java_cards = parse_java_cards()
    test_refs = scan_test_references()
    decks = json.loads(PRECONS_FILE.read_text(encoding="utf-8"))

    target = args.target.lower()
    matched = [
        d
        for d in decks
        if d["id"].lower() == target
        or d["setCode"].lower() == target
        or target in d["name"].lower()
    ]
    if not matched:
        print(f"No preconstructed deck or set matching '{args.target}'.", file=sys.stderr)
        sys.exit(1)

    remaining_ids: list[str] = []
    seen_rem: set[str] = set()

    for d in matched:
        lib_tot = lib_fin = lib_part = lib_stub = crypt_tot = 0
        rem_rows = []
        for cid in d["cards"]:
            jc = java_cards.get(cid)
            if not jc:
                continue
            if jc["is_crypt"]:
                crypt_tot += 1
            else:
                lib_tot += 1
                st = jc["status"]
                if st == "Finished":
                    lib_fin += 1
                elif st == "Partial":
                    lib_part += 1
                    rem_rows.append(jc)
                else:
                    lib_stub += 1
                    rem_rows.append(jc)
        badge = "DONE" if (lib_part == 0 and lib_stub == 0) else f"{lib_fin}/{lib_tot} fin, {lib_part} partial, {lib_stub} stub"
        print(f"{d['id']:12s} | {d['setName']} - {d['name']:24s} | {badge} ({crypt_tot} crypt)")
        for jc in sorted(rem_rows, key=lambda x: (x["status"], x["file"], x["name"].lower())):
            print(f"    - {jc['id']}  {jc['name']:36s} [{jc['type']}] ({jc['status']})  {jc['rel_path']}:{jc['line']}")
            if jc["id"] not in seen_rem:
                seen_rem.add(jc["id"])
                remaining_ids.append(jc["id"])

    print(f"\nUnique remaining library cards across selection: {len(remaining_ids)}")

    if args.brief and remaining_ids:
        print()
        for cid in remaining_ids:
            print_card_brief(
                cid,
                by_id.get(cid),
                java_cards.get(cid),
                test_refs.get(cid, []),
                show_rulings=not args.no_rulings,
                show_stub=not args.no_stub,
            )


def cmd_find_vampires(args: argparse.Namespace) -> None:
    java_cards = parse_java_cards()
    req_discs = [d.strip() for d in args.disc.split(",") if d.strip()] if args.disc else []
    results = []
    for jc in java_cards.values():
        if jc["type"] != "Vampire":
            continue
        if args.clan and args.clan.lower() not in jc["clan"].lower():
            continue
        if args.group and jc["group"] != str(args.group):
            continue
        if args.sect and args.sect.upper() != jc["sect"].upper():
            continue
        if args.min_cap is not None and jc["capacity"] < args.min_cap:
            continue
        if args.max_cap is not None and jc["capacity"] > args.max_cap:
            continue
        if req_discs:
            tokens = jc["disciplines"].split()
            ok = True
            for rd in req_discs:
                if rd.isupper():
                    if rd not in tokens:
                        ok = False
                        break
                else:
                    if rd.lower() not in [t.lower() for t in tokens]:
                        ok = False
                        break
            if not ok:
                continue
        results.append(jc)

    results.sort(key=lambda x: (x["group"], x["capacity"], x["name"]))
    print(f"Found {len(results)} matching vampire(s) (showing up to {args.limit}):")
    for jc in results[: args.limit]:
        print(
            f"  {jc['id']}  {jc['name']:38s} | {jc['clan']:18s} | {jc['sect']:11s} | "
            f"G{jc['group']} Cap {jc['capacity']:2d} | {jc['disciplines']}"
        )


def cmd_status(args: argparse.Namespace) -> None:
    java_cards = parse_java_cards()
    counts = Counter(jc["status"] for jc in java_cards.values())
    lib_tot = sum(1 for jc in java_cards.values() if not jc["is_crypt"])
    crypt_tot = sum(1 for jc in java_cards.values() if jc["is_crypt"])

    print(f"Total registered cards: {len(java_cards)} ({lib_tot} Library, {crypt_tot} Crypt)")
    for st in (
        "Finished",
        "Partial",
        "Unfinished (Stub)",
        "Crypt (Special)",
        "Crypt (Vanilla)",
        "Crypt (Base Only)",
    ):
        print(f"  {st:20s}: {counts[st]:4d}")

    if args.decks:
        decks = json.loads(PRECONS_FILE.read_text(encoding="utf-8"))
        print("\nPrecon Set Readiness (Library):")
        by_set: dict[str, set[str]] = defaultdict(set)
        set_names: dict[str, str] = {}
        for d in decks:
            sc = d["setCode"]
            set_names[sc] = d["setName"]
            for cid in d["cards"]:
                if cid in java_cards and not java_cards[cid]["is_crypt"]:
                    by_set[sc].add(cid)
        for sc in sorted(by_set):
            if args.set and args.set.lower() != sc.lower():
                continue
            cids = by_set[sc]
            fin = sum(1 for c in cids if java_cards[c]["status"] == "Finished")
            part = sum(1 for c in cids if java_cards[c]["status"] == "Partial")
            stub = len(cids) - fin - part
            pct = (100.0 * fin / len(cids)) if cids else 100.0
            print(f"  {sc:8s} ({set_names[sc]:30s}): {fin:3d}/{len(cids):3d} ({pct:5.1f}%) | {part:2d} partial, {stub:3d} stub")


def build_parser() -> argparse.ArgumentParser:
    p = argparse.ArgumentParser(description="VTES Engine card analysis & KRCG cache tool")
    sub = p.add_subparsers(dest="command", required=True)

    sub.add_parser("refresh", help="Download latest vtes.json from KRCG into .cache/vtes.json")

    pb = sub.add_parser("brief", help="Print developer brief for one or more card IDs or names")
    pb.add_argument("queries", nargs="+", help="Card ID(s) or name(s)")
    pb.add_argument("--no-rulings", action="store_true", help="Omit official rulings")
    pb.add_argument("--no-stub", action="store_true", help="Omit current Java stub snippet")

    pd = sub.add_parser("deck", help="Inspect a precon deck or set code (e.g. V5C:PTz, SV5, V5H:PH)")
    pd.add_argument("target", help="Deck ID, set code, or partial deck name")
    pd.add_argument("--brief", action="store_true", help="Also print full developer briefs for all remaining cards")
    pd.add_argument("--no-rulings", action="store_true", help="Omit rulings when --brief is used")
    pd.add_argument("--no-stub", action="store_true", help="Omit Java stub when --brief is used")

    pv = sub.add_parser("find-vampires", help="Find vampire card IDs by clan, group, discipline, sect, or capacity")
    pv.add_argument("--clan", help="Clan substring filter (e.g. Tzimisce, Salubri)")
    pv.add_argument("--group", type=int, help="Crypt group (1-7)")
    pv.add_argument("--disc", help="Comma-separated disciplines (uppercase = superior, lowercase = any; e.g. THA,cel)")
    pv.add_argument("--sect", help="Sect filter (e.g. CAMARILLA, ANARCH, SABBAT)")
    pv.add_argument("--min-cap", type=int, help="Minimum capacity")
    pv.add_argument("--max-cap", type=int, help="Maximum capacity")
    pv.add_argument("--limit", type=int, default=20, help="Max results to display (default 20)")

    ps = sub.add_parser("status", help="Show card implementation status summary")
    ps.add_argument("--decks", action="store_true", help="Include per-set precon deck readiness")
    ps.add_argument("--set", help="Filter precon readiness to a single set code (e.g. SV5, V5C)")
    return p


def main(argv: list[str] | None = None) -> int:
    parser = build_parser()
    args = parser.parse_args(argv)
    if args.command == "refresh":
        refresh_cache()
    elif args.command == "brief":
        cmd_brief(args)
    elif args.command == "deck":
        cmd_deck(args)
    elif args.command == "find-vampires":
        cmd_find_vampires(args)
    elif args.command == "status":
        cmd_status(args)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
