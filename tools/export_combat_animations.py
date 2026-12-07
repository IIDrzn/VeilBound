#!/usr/bin/env python3
"""Export Veilbound's editable Blockbench project into the single runtime JSON.

Python 3.10+, standard library only. Keep the metadata sidecar for gameplay
markers, routes, and damage. Use --check to compare exported numeric tracks
against the checked-in runtime resource without writing.
"""
import argparse
import json
import math
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RIG = ROOT / "animation" / "veilbound_player.bbmodel"
META = ROOT / "animation" / "combat_metadata.json"
TARGET = ROOT / "src/main/resources/assets/maxmod/player_animations/veilbound_combat.json"
BONES = {"body", "torso", "head", "right_arm", "left_arm", "right_leg", "left_leg", "right_item", "left_item"}
STYLES = ("unarmed", "cursed_energy", "ghoul", "swordsmanship")
ROUTES = {"normal", "alternate_opener", "dodge_counter", "aerial", "extension", "alternate_finisher", "signature", "launcher", "pursuit", "air_one", "air_two", "air_finish"}

def read(path):
    return json.loads(path.read_text(encoding="utf-8"))

def num(value):
    result = float(value)
    if not math.isfinite(result) or abs(result) > 1440:
        raise ValueError("Non-finite or out-of-range keyframe")
    return round(result, 5)

def timestamp(value):
    return format(round(float(value), 5), ".5f").rstrip("0").rstrip(".") or "0"

def export(project, metadata):
    clips = {}
    for animation in project["animations"]:
        name = animation["name"]
        if name not in metadata:
            raise ValueError(f"Missing gameplay metadata for {name}")
        if name in clips or not re.fullmatch(r"[a-z_]+_[1-9][0-9]*", name):
            raise ValueError(f"Duplicate or invalid clip name: {name}")
        seconds = round(float(animation["length"]), 5)
        if not .20 <= seconds <= 2:
            raise ValueError(f"{name}: length must be 0.20-2.00 seconds")
        if abs(seconds*20-round(seconds*20)) > .001:
            raise ValueError(f"{name}: length must be a whole server tick")
        info = metadata[name]
        if info["route"] not in ROUTES or not 0 <= info["mastery"] <= 100:
            raise ValueError(f"{name}: invalid route or mastery")
        if not 0 < float(info["hit"]) < 1 or not .1 <= float(info["damage"]) <= 2:
            raise ValueError(f"{name}: invalid impact or damage")
        if info["reaction"] not in {"light","heavy","launcher","air","slam","none"} or not 0 <= info["stun"] <= 16 or not 0 <= info["lunge"] <= 1.5 or not info["hit"] <= info["cancel"] <= 1 or not 0 <= info["defend"] <= 1:
            raise ValueError(f"{name}: invalid combat flow metadata")
        bones = {}
        for animator in animation["animators"].values():
            if animator.get("type") != "bone":
                continue
            source = animator["name"]
            bend = source.endswith("_bend")
            bone = source[:-5] if bend else source
            if bone not in BONES:
                continue
            for key in animator.get("keyframes", []):
                channel = key["channel"]
                if bend:
                    if channel != "rotation":
                        continue
                    channel = "bend"
                elif channel not in ("rotation", "position"):
                    continue
                points = key["data_points"]
                if len(points) != 1:
                    raise ValueError(f"{name}: split pre/post keyframes are unsupported")
                xyz = [num(points[0][axis]) for axis in "xyz"]
                if bend:
                    xyz[0] = -xyz[0]
                time = float(key["time"])
                if not 0 <= time <= seconds + .00001:
                    raise ValueError(f"{name}: key outside clip")
                track = bones.setdefault(bone, {}).setdefault(channel, {})
                t = timestamp(time)
                if t in track:
                    raise ValueError(f"{name}: duplicate key {bone}/{channel}/{t}")
                track[t] = {"vector": xyz, "easing": "linear"} if bend else {"post": xyz, "lerp_mode": "catmullrom" if key.get("interpolation") == "catmullrom" else "linear"}
        for channels in bones.values():
            for channel, track in list(channels.items()):
                channels[channel] = dict(sorted(track.items(), key=lambda item: float(item[0])))
        clips[name] = {"loop": False, "animation_length": seconds, "player_animation_library": {"applyBendToOtherBones": False}, "bones": bones, "veilbound": info}
    if set(metadata) != set(clips):
        raise ValueError("Project and metadata clip names differ")
    for style in STYLES:
        slots = sorted(int(name[len(style)+1:]) for name in clips if name.startswith(style+"_"))
        if not slots or slots != list(range(1, len(slots)+1)):
            raise ValueError(f"{style}: clip IDs must remain contiguous, append new slots")
        routes = [clips[f"{style}_{i}"]["veilbound"]["route"] for i in slots]
        if routes[0] != "normal" or routes.count("normal") < 2 or any(routes.count(route) != 1 for route in ROUTES-{"normal"}):
            raise ValueError(f"{style}: retain base clips and one clip per named route")
    return {"format_version": "1.8.0", "animations": clips}

def normalized(data):
    # Compare values, not Blockbench formatting or integer/float spelling.
    result = {}
    for name, clip in data["animations"].items():
        tracks = {}
        for bone, channels in clip["bones"].items():
            for channel, track in channels.items():
                tracks[(bone, channel)] = {float(t): tuple(v if isinstance(v,list) else v.get("post",v.get("vector"))) for t,v in track.items()}
        result[name] = (clip["animation_length"],clip["veilbound"],tracks)
    return result

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--project", type=Path, default=RIG)
    parser.add_argument("--metadata", type=Path, default=META)
    parser.add_argument("--output", type=Path, default=TARGET)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    result = export(read(args.project), read(args.metadata))
    if args.check:
        if normalized(result) != normalized(read(args.output)):
            raise SystemExit("Animation data differs; export before building")
        print(f"Verified {len(result['animations'])} clips")
    else:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
        print(f"Exported {len(result['animations'])} clips to {args.output}")

if __name__ == "__main__":
    main()
