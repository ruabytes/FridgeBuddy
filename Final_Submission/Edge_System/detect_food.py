
from pathlib import Path
from collections import Counter
from ultralytics import YOLO
import json

# Project folders
EDGE_DIR = Path(__file__).resolve().parent
INPUT_DIR = EDGE_DIR / "images"
OUTPUT_DIR = EDGE_DIR / "results"

BEFORE_IMAGE = INPUT_DIR / "before.png"
AFTER_IMAGE = INPUT_DIR / "after.png"

# Supported COCO classes
FOOD_CLASSES = {
    46: "banana",
    47: "apple",
    49: "orange",
    51: "carrot",
}


def detect_food(image_path, model):
    print(f"\nAnalyzing: {image_path.name}")

    results = model.predict(
        source=str(image_path),
        classes=list(FOOD_CLASSES.keys()),
        conf=0.40,
        imgsz=640,
        verbose=False
    )

    result = results[0]

    detected_foods = []

    for box in result.boxes:
        class_id = int(box.cls[0].item())
        confidence = float(box.conf[0].item())

        if class_id not in FOOD_CLASSES:
            continue

        name = FOOD_CLASSES[class_id]

        detected_foods.append({
            "name": name,
            "confidence": round(confidence, 3)
        })

        print(
            f"Detected: {name} "
            f"({confidence * 100:.1f}%)"
        )

    output_image = (
        OUTPUT_DIR / f"detected_{image_path.name}"
    )

    result.save(filename=str(output_image))

    return detected_foods


def compare_foods(before_foods, after_foods):

    before_counts = Counter(
        item["name"] for item in before_foods
    )

    after_counts = Counter(
        item["name"] for item in after_foods
    )

    changes = []

    for name in sorted(FOOD_CLASSES.values()):

        before = before_counts[name]
        after = after_counts[name]

        difference = after - before

        if difference > 0:
            status = "ADDED"
            quantity = difference

        elif difference < 0:
            status = "REMOVED"
            quantity = abs(difference)

        else:
            status = "UNCHANGED"
            quantity = 0

        changes.append({
            "name": name,
            "before": before,
            "after": after,
            "status": status,
            "quantity_changed": quantity
        })

        print(
            f"{name}: {before} -> {after} "
            f"[{status}]"
        )

    return changes


def main():

    INPUT_DIR.mkdir(
        parents=True,
        exist_ok=True
    )

    OUTPUT_DIR.mkdir(
        parents=True,
        exist_ok=True
    )

    if not BEFORE_IMAGE.exists():
        print("Missing: edge/images/before.jpg")
        return

    if not AFTER_IMAGE.exists():
        print("Missing: edge/images/after.jpg")
        return

    print("Loading YOLO model...")

    model = YOLO("yolov5nu.pt")

    before_foods = detect_food(
        BEFORE_IMAGE, model
    )

    after_foods = detect_food(
        AFTER_IMAGE, model
    )

    print("\n===== FOOD CHANGES =====")

    changes = compare_foods(
        before_foods,
        after_foods
    )

    output = {
        "before": before_foods,
        "after": after_foods,
        "changes": changes
    }

    result_file = (
        OUTPUT_DIR / "food_changes.json"
    )

    with open(
        result_file,
        "w",
        encoding="utf-8"
    ) as file:
        json.dump(
            output,
            file,
            indent=4
        )

    print("\nDetection completed!")
    print(f"Results saved to: {OUTPUT_DIR}")


if __name__ == "__main__":
    main()
