"""Check that the published BCLib and Ascendant Arcana loaded in the same client."""

import argparse
from pathlib import Path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("game_dir", type=Path)
    parser.add_argument("--loader", required=True, choices=["fabric", "neoforge"])
    parser.add_argument("--log", default="logs/latest.log")
    args = parser.parse_args()
    log = (args.game_dir / args.log).read_text(encoding="utf-8", errors="replace")
    if "ascendant_arcana" not in log:
        raise AssertionError("Ascendant Arcana is missing from the client log")
    if "InvalidInjectionException" in log or "Mixin apply for mod ascendant_arcana failed" in log:
        raise AssertionError("Ascendant Arcana failed to apply its mixin")
    relative = ("net/minecraft/class_471.class" if args.loader == "fabric"
                else "net/minecraft/client/gui/screens/inventory/AnvilScreen.class")
    transformed = args.game_dir / ".mixin.out/class" / relative
    if b"drawErrorIconWhenOutOfCap" not in transformed.read_bytes():
        raise AssertionError("Ascendant Arcana's anvil hook is missing from the transformed class")
    if "textures/atlas/gui.png-atlas" not in log:
        raise AssertionError("Client did not finish loading the GUI atlas")
    print("BCLib and Ascendant Arcana loaded with the anvil hook")


if __name__ == "__main__":
    main()
