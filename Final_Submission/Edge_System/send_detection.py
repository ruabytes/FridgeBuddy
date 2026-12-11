
import json
import os
import urllib.request
import urllib.error
from pathlib import Path

EDGE_DIR = Path(__file__).resolve().parent

RESULT_FILE = EDGE_DIR / "results" / "food_changes.json"

API_URL = "https://ruabytes.pythonanywhere.com/api/detections/"


def main():

    token = os.environ.get("FRIDGEBUDDY_API_TOKEN")

    if not token:
        print("ERROR: API Token is missing.")
        return

    if not RESULT_FILE.exists():
        print("ERROR: food_changes.json not found.")
        return

    with open(RESULT_FILE, "r", encoding="utf-8") as file:
        result = json.load(file)

    changes = result.get("changes", [])

    for change in changes:

        if change["status"] == "UNCHANGED":
            continue

        data = {
            "food_name": change["name"] + "_0341",
            "before_count": change["before"],
            "after_count": change["after"],
            "quantity_changed": change["quantity_changed"],
            "status": change["status"],
        }

        request = urllib.request.Request(
            API_URL,
            data=json.dumps(data).encode("utf-8"),
            headers={
                "Authorization": f"Token {token}",
                "Content-Type": "application/json",
            },
            method="POST",
        )

        try:
            with urllib.request.urlopen(
                request, timeout=10
            ) as response:

                print(
                    f"Saved: {data['food_name']} "
                    f"{data['status']} "
                    f"HTTP {response.status}"
                )

        except urllib.error.HTTPError as error:
            print(
                "API Error:",
                error.code,
                error.read().decode("utf-8")
            )

        except urllib.error.URLError as error:
            print("Connection Error:", error.reason)


if __name__ == "__main__":
    main()
