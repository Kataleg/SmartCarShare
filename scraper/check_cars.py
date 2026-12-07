import re

with open(r'../app/src/main/java/kz/smartcarshare/app/data/Car.kt', 'r', encoding='utf-8') as f:
    content = f.read()

sample_cars_block = content.split('val sampleCars = listOf(')[1]

# Extract all Car(...) declarations
car_pattern = re.compile(r'Car\(\s*(\d+),\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)"')
matches = car_pattern.findall(sample_cars_block)

print(f"Total cars parsed: {len(matches)}\n")

mismatches = []
for cid, name, company, location in matches:
    comp_l = company.lower()
    loc_l = location.lower()
    name_l = name.lower()

    # Simulate getCarDirectUrl logic
    target_site = "UNKNOWN"
    if "cash" in comp_l or "cashauto" in loc_l:
        target_site = "CashAuto"
    elif "sodex" in comp_l or "sodex" in loc_l:
        target_site = "Sodex"
    elif "nur auto" in comp_l or "nurauto" in comp_l or "nur auto" in loc_l:
        target_site = "NurAuto"
    elif "region" in comp_l or "region" in loc_l:
        target_site = "RegionRent"
    elif "qazqar" in comp_l or "qazqar" in loc_l:
        target_site = "QazQar"
    elif "rent cars" in comp_l or "rent cars" in loc_l:
        target_site = "RentCarsKz"
    elif "kazprokat" in comp_l or "kazprokat" in loc_l:
        target_site = "Kazprokat"
    elif "silk" in comp_l or "silk" in loc_l:
        target_site = "SilkWay"
    else:
        target_site = "FALLBACK_OTHER"

    if target_site == "CashAuto" and "cash" not in comp_l:
        mismatches.append((cid, name, company, location, target_site))

print(f"Mismatches count: {len(mismatches)}")
for m in mismatches:
    print("  MISMATCH:", m)
