# Synthetic Sample Database

This folder contains a synthetic database generator for local development and demos. It does not require a PostgreSQL instance — it produces JSON snapshots and an SQLite file (`synthetic.db`).

How to use

1. Ensure you have Python 3.8+ installed.
2. From the repository root run:

```powershell
python db/sample/generate_synthetic_db.py --out db/sample/output --sqlite db/sample/synthetic.db --vehicles 10 --users 5
```

Files produced

- `db/sample/output/*.json` — JSON exports for each table: `vehicles.json`, `vehicle_colors.json`, etc.
- `db/sample/synthetic.db` — a small SQLite DB with core tables for quick queries.

Notes

- The generator is dependency-free (standard library only).
- Use these artifacts for frontend development, mock servers, or import into other tooling.
