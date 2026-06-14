"""Synthetic DB generator for Primitive Vehicle Configurator
Writes JSON exports and an SQLite file for local development.
Usage:
  python generate_synthetic_db.py --out db/sample/output --sqlite db/sample/synthetic.db --vehicles 10 --users 5
"""
import argparse
import json
import os
import random
import sqlite3
import uuid
from datetime import datetime

PRNG = random.Random(42)

BRANDS = ["Aurora", "Vantus", "Orion", "Zephyr"]
CATEGORIES = ["Sedan", "SUV", "Hatchback", "Coupe", "Sports", "EV"]
COLORS = [
    ("Arctic White", "solid", 0),
    ("Graphite Metallic", "metallic", 1250),
    ("Matte Onyx", "matte", 1750),
    ("Sunset Pearl", "pearlescent", 2250),
]
WHEELS = [
    ("18in Standard", 18, 0),
    ("19in Sport", 19, 1200),
    ("20in Performance", 20, 2500),
]
INTERIORS = [
    ("Cloth Standard", 0),
    ("Leather Premium", 3500),
    ("Alcantara Sport", 4500),
]
ENGINES = [
    ("2.0T Petrol", "petrol", 250, 370, 230, 0),
    ("2.5 Hybrid", "hybrid", 220, 320, 210, 3500),
    ("Electric Drive 300", "electric", 300, 400, 480, 8000),
]
PACKAGES = [
    ("Technology Package", ["HUD", "Premium Audio"], 2000),
    ("Sport Package", ["Adaptive Suspension", "Sport Brakes"], 4500),
]
ACCESSORIES = [
    ("Roof Rack", 350),
    ("Carbon Spoiler", 800),
    ("All-Weather Mats", 150),
]


def uid():
    return str(uuid.uuid4())


def timestamp():
    return datetime.utcnow().isoformat() + "Z"


def generate_vehicles(n):
    vehicles = []
    for i in range(n):
        brand = PRNG.choice(BRANDS)
        model = f"{brand} {PRNG.choice(['A','S','X','GT'])}{PRNG.randint(1,9)}-{2026+PRNG.randint(0,1)}"
        base_price = PRNG.choice([39999, 49999, 59999, 74999])
        vid = uid()
        assets = {
            "glb": f"assets/{brand.lower()}/{model.replace(' ','_')}/model.glb",
            "hdr": f"assets/{brand.lower()}/{model.replace(' ','_')}/env.hdr",
            "thumbnail": f"assets/{brand.lower()}/{model.replace(' ','_')}/thumb.jpg",
        }
        vehicle = {
            "id": vid,
            "brand": brand,
            "model": model,
            "category": PRNG.choice(CATEGORIES),
            "base_price": base_price,
            "sku": f"{brand[:3].upper()}-{PRNG.randint(1000,9999)}",
            "metadata": {
                "assets": assets,
            },
            "created_at": timestamp(),
        }
        vehicles.append(vehicle)
    return vehicles


def generate_related(vehicles):
    colors = []
    wheels = []
    interiors = []
    engines = []
    packages = []
    accessories = []

    for v in vehicles:
        for c in COLORS:
            colors.append({
                "id": uid(),
                "vehicle_id": v["id"],
                "name": c[0],
                "type": c[1],
                "price": c[2],
                "material": {"roughness": 0.5, "metalness": 0.1},
                "created_at": timestamp(),
            })
        for w in WHEELS:
            wheels.append({
                "id": uid(),
                "vehicle_id": v["id"],
                "name": w[0],
                "diameter": w[1],
                "price": w[2],
                "created_at": timestamp(),
            })
        for it in INTERIORS:
            interiors.append({
                "id": uid(),
                "vehicle_id": v["id"],
                "name": it[0],
                "materials": {"seat": "leather" if "Leather" in it[0] else "cloth"},
                "price": it[1],
                "created_at": timestamp(),
            })
        for en in ENGINES:
            engines.append({
                "id": uid(),
                "vehicle_id": v["id"],
                "name": en[0],
                "type": en[1],
                "horsepower": en[2],
                "torque": en[3],
                "top_speed": en[4],
                "price": en[5],
                "created_at": timestamp(),
            })
        for p in PACKAGES:
            packages.append({
                "id": uid(),
                "vehicle_id": v["id"],
                "name": p[0],
                "items": p[1],
                "price": p[2],
                "created_at": timestamp(),
            })
        for a in ACCESSORIES:
            accessories.append({
                "id": uid(),
                "vehicle_id": v["id"],
                "name": a[0],
                "price": a[1],
                "metadata": {},
                "created_at": timestamp(),
            })
    return colors, wheels, interiors, engines, packages, accessories


def generate_users(n):
    roles = ["USER", "ADMIN"]
    users = []
    for i in range(n):
        uid_u = uid()
        email = f"user{i+1}@example.com"
        users.append({
            "id": uid_u,
            "email": email,
            "password_hash": "<hashed_password>",
            "full_name": f"User {i+1}",
            "is_active": True,
            "is_email_verified": True,
            "created_at": timestamp(),
            "roles": ["USER"] if i > 0 else ["ADMIN", "USER"],
        })
    return users


def generate_saved_configs(users, vehicles, count=10):
    saved = []
    for i in range(count):
        user = PRNG.choice(users)
        vehicle = PRNG.choice(vehicles)
        payload = {
            "vehicle_id": vehicle["id"],
            "color": PRNG.choice(COLORS)[0],
            "wheels": PRNG.choice(WHEELS)[0],
            "interior": PRNG.choice(INTERIORS)[0],
            "engine": PRNG.choice(ENGINES)[0],
            "packages": [PRNG.choice(PACKAGES)[0][0]] if PRNG.random() > 0.7 else [],
        }
        price = vehicle["base_price"] + PRNG.randint(0,10000)
        saved.append({
            "id": uid(),
            "user_id": user["id"],
            "vehicle_id": vehicle["id"],
            "config_key": uuid.uuid4().hex[:8].upper(),
            "payload": payload,
            "price": price,
            "is_public": False,
            "created_at": timestamp(),
        })
    return saved


def generate_quotes(saved_configs):
    quotes = []
    for s in saved_configs[: max(1, len(saved_configs)//3)]:
        quotes.append({
            "id": uid(),
            "saved_configuration_id": s["id"],
            "requester_name": "John Doe",
            "requester_email": "john.doe@example.com",
            "dealer_id": None,
            "status": "pending",
            "payload": s["payload"],
            "created_at": timestamp(),
        })
    return quotes


def generate_analytics(users, vehicles, count=50):
    events = []
    for i in range(count):
        events.append({
            "id": uid(),
            "event_type": PRNG.choice(["view_vehicle", "start_config", "save_config", "request_quote"]),
            "user_id": PRNG.choice(users)["id"],
            "properties": {"vehicle_id": PRNG.choice(vehicles)["id"]},
            "occurred_at": timestamp(),
        })
    return events


def write_json(out_dir, name, data):
    path = os.path.join(out_dir, f"{name}.json")
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2)
    print(f"Wrote {path}")


def write_sqlite(sqlite_path, data_map):
    conn = sqlite3.connect(sqlite_path)
    cur = conn.cursor()
    # minimal tables for demo purposes
    cur.execute('''CREATE TABLE IF NOT EXISTS vehicles(id TEXT PRIMARY KEY, brand TEXT, model TEXT, category TEXT, base_price REAL)''')
    cur.execute('''CREATE TABLE IF NOT EXISTS users(id TEXT PRIMARY KEY, email TEXT, full_name TEXT)''')
    cur.execute('''CREATE TABLE IF NOT EXISTS saved_configurations(id TEXT PRIMARY KEY, user_id TEXT, vehicle_id TEXT, config_key TEXT, price REAL)''')

    for v in data_map.get("vehicles", []):
        cur.execute('INSERT OR REPLACE INTO vehicles(id, brand, model, category, base_price) VALUES(?,?,?,?,?)',
                    (v["id"], v["brand"], v["model"], v.get("category"), v.get("base_price")))
    for u in data_map.get("users", []):
        cur.execute('INSERT OR REPLACE INTO users(id, email, full_name) VALUES(?,?,?)',
                    (u["id"], u["email"], u["full_name"]))
    for s in data_map.get("saved_configurations", []):
        cur.execute('INSERT OR REPLACE INTO saved_configurations(id, user_id, vehicle_id, config_key, price) VALUES(?,?,?,?,?)',
                    (s["id"], s["user_id"], s["vehicle_id"], s["config_key"], s["price"]))

    conn.commit()
    conn.close()
    print(f"Wrote SQLite DB at {sqlite_path}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", default="db/sample/output")
    parser.add_argument("--sqlite", default="db/sample/synthetic.db")
    parser.add_argument("--vehicles", type=int, default=5)
    parser.add_argument("--users", type=int, default=3)
    args = parser.parse_args()

    os.makedirs(args.out, exist_ok=True)

    vehicles = generate_vehicles(args.vehicles)
    colors, wheels, interiors, engines, packages, accessories = generate_related(vehicles)
    users = generate_users(args.users)
    saved_configs = generate_saved_configs(users, vehicles, count=max(5, args.vehicles))
    quotes = generate_quotes(saved_configs)
    analytics = generate_analytics(users, vehicles, count=50)

    datasets = {
        "vehicles": vehicles,
        "vehicle_colors": colors,
        "vehicle_wheels": wheels,
        "vehicle_interiors": interiors,
        "vehicle_engines": engines,
        "vehicle_packages": packages,
        "vehicle_accessories": accessories,
        "users": users,
        "saved_configurations": saved_configs,
        "quotes": quotes,
        "analytics_events": analytics,
    }

    for name, data in datasets.items():
        write_json(args.out, name, data)

    write_sqlite(args.sqlite, {"vehicles": vehicles, "users": users, "saved_configurations": saved_configs})


if __name__ == "__main__":
    main()
