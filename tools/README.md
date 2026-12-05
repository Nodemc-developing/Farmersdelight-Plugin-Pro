# Repository checks

Run these commands from the repository root. Install PyYAML with `python -m pip install pyyaml`. The [lint workflow](../.github/workflows/ci.yml) runs the checks and their fixtures in CI.

| Command | Checks |
| --- | --- |
| `python tools/strip_ce_comments.py --check` | Shipped CraftEngine configuration carries no comments. |
| `python tools/meal_icons.py --check` | Every cooking-pot output has a matching meal icon and a resolvable 16×16 texture. |
| `python tools/check_content_pack.py --quiet` | Required player items have reachable categories, models, textures and recipes at the listed version boundaries. |
| `python tools/check_lang_keys.py --quiet` | Plugin and client translations cover referenced keys, names and named placeholders. |
| `python tools/check_api_boundary.py --quiet` | Addon-facing code uses the public API. |
| `python tools/check_config_paths.py --quiet` | Literal configuration paths exist in the files shipped with the plugin. |

`strip_ce_comments.py` and `meal_icons.py` write changes when run without `--check`. Run `test_content_pack.py`, `test_lang_keys.py`, and `test_meal_icons.py` to exercise checker fixtures.

The content checker uses the reviewed inventory in `content-pack-contract.json`, so a missing feature still fails validation. Use `--root` to check extracted packs, `--version` to select one boundary, or `--json` for a report. CraftEngine behavior and client appearance are checked separately in the [verification records](../verification/README.md).

`generate-fluid-content.py` regenerates tank item and block definitions. Fluid recipes are maintained in `farmersdelight_fluids/configuration/fluid_recipes.yml`.
