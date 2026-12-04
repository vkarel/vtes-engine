"""Unit tests for scripts/card-brief.py."""

from __future__ import annotations

import importlib.util
import io
import unittest
from contextlib import redirect_stdout
from pathlib import Path

SCRIPT_PATH = Path(__file__).resolve().parent / "card-brief.py"
SPEC = importlib.util.spec_from_file_location("card_brief", SCRIPT_PATH)
assert SPEC is not None and SPEC.loader is not None
card_brief = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(card_brief)


class CardBriefTests(unittest.TestCase):
    def test_parse_java_cards_finds_all_4212_and_detects_recently_implemented(self) -> None:
        cards = card_brief.parse_java_cards()
        self.assertEqual(len(cards), 4212)
        # Recently completed V5 Banu Haqim + Salubri batch
        for cid in ("102252", "100162", "102228", "101664", "100208", "100744", "102226", "101171", "101487"):
            self.assertEqual(cards[cid]["status"], "Finished", f"Expected {cid} Finished")
        # Still-unfinished stub
        self.assertEqual(cards["100055"]["status"], "Unfinished (Stub)")  # Anarch Revolt
        # Still-partial ally
        self.assertEqual(cards["102144"]["status"], "Partial")  # War Ghoul

    def test_detect_primitives_identifies_common_vtes_patterns(self) -> None:
        hints = card_brief.detect_primitives(
            "Unique location. Hunting ground. Trifle. You can lock this card to cancel a frenzy card as it is played."
        )
        joined = "\n".join(hints)
        self.assertIn("trifle()", joined)
        self.assertIn("huntingGround()", joined)
        self.assertIn("locationPlay", joined)
        self.assertIn("CANCEL_WINDOW", joined)

    def test_cli_brief_deck_and_find_vampires(self) -> None:
        buf = io.StringIO()
        with redirect_stdout(buf):
            rc = card_brief.main(["brief", "100055", "--no-stub"])
        self.assertEqual(rc, 0)
        out = buf.getvalue()
        self.assertIn("[100055] Anarch Revolt", out)
        self.assertIn("Official KRCG Text", out)

        buf = io.StringIO()
        with redirect_stdout(buf):
            rc = card_brief.main(["deck", "V5C:PTz"])
        self.assertEqual(rc, 0)
        self.assertIn("V5C:PTz", buf.getvalue())

        buf = io.StringIO()
        with redirect_stdout(buf):
            rc = card_brief.main(["find-vampires", "--clan", "Salubri", "--group", "7", "--disc", "AUS"])
        self.assertEqual(rc, 0)
        self.assertIn("201663", buf.getvalue())


if __name__ == "__main__":
    unittest.main()
