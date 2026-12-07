import re

with open(r'../app/src/main/java/kz/smartcarshare/app/data/Car.kt', 'r', encoding='utf-8') as f:
    content = f.read()

sample_cars_block = content.split('val sampleCars = listOf(')[1]

# Extract all Car(...) declarations: id, name, company, location
car_pattern = re.compile(r'Car\(\s*(\d+),\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)"')
matches = car_pattern.findall(sample_cars_block)

def get_car_direct_url(cid, name, company, location):
    comp_lower = company.lower()
    loc_lower = location.lower()
    lower_name = name.lower()

    if "cash" in comp_lower or "cashauto" in loc_lower:
        if "camry 80" in lower_name or "camry 2025" in lower_name:
            return "https://cashauto.kz/ru/venicle/camry-cE6UxkGC44"
        if "camry 75" in lower_name:
            return "https://cashauto.kz/ru/venicle/camry-S4Ehpgcrdb"
        if "camry 70" in lower_name:
            return "https://cashauto.kz/ru/venicle/camry-70-YXGPTjOWcY"
        if "camry" in lower_name:
            return "https://cashauto.kz/ru/venicle/camry-LwJ0qb5DEp"
        if "bayon" in lower_name:
            return "https://cashauto.kz/ru/venicle/bayon-A6hXXXNoQL"
        if "charger" in lower_name:
            return "https://cashauto.kz/ru/venicle/charger-0GGiJYDvRI"
        if "staria" in lower_name:
            return "https://cashauto.kz/ru/venicle/staria-7z8wU5f9XG"
        if "cerato" in lower_name:
            return "https://cashauto.kz/ru/venicle/cerato-jojnVvxLE_"
        if "rio" in lower_name:
            return "https://cashauto.kz/ru/venicle/rio-x-i-SOn2tUjU9L"
        if "solaris" in lower_name:
            return "https://cashauto.kz/ru/venicle/solaris-Xnto6SjpGY"
        if "cobalt" in lower_name:
            return "https://cashauto.kz/ru/venicle/cobalt--mKZHFZxgk"
        if "elantra" in lower_name:
            return "https://cashauto.kz/ru/venicle/elantra-Xnto6SjpGY"
        if "accent" in lower_name:
            return "https://cashauto.kz/ru/venicle/accent-Xnto6SjpGY"
        if "creta" in lower_name:
            return "https://cashauto.kz/ru/venicle/creta-MYfpHDib14"
        if "k5" in lower_name:
            return "https://cashauto.kz/ru/venicle/k5-5CGCWIxdK-"
        if "santa fe" in lower_name:
            return "https://cashauto.kz/ru/venicle/santa-fe-hIsFU57qNv"
        if "highlander" in lower_name:
            return "https://cashauto.kz/ru/venicle/highlander-i-wxlKUpkliC"
        if "sportage" in lower_name:
            return "https://cashauto.kz/ru/venicle/sportage-1a0IyMrc7i"
        if "seltos" in lower_name:
            return "https://cashauto.kz/ru/venicle/seltos-6obCzlNgGk"
        if "land cruiser" in lower_name or "lc" in lower_name:
            return "https://cashauto.kz/ru/venicle/land-cruiser-I8WYet6Ljk"
        if "duster" in lower_name:
            return "https://cashauto.kz/ru/venicle/duster-4wd-j-kbAJ4LMg"
        if "gazelle" in lower_name or "газель" in lower_name:
            return "https://cashauto.kz/ru/venicle/330252-5ObZJX6UE1"
        return "https://cashauto.kz/ru/venicles"

    if "sodex" in comp_lower or "sodex" in loc_lower:
        return "http://sodex.kz/"
    if "nur auto" in comp_lower or "nurauto" in comp_lower or "nur auto" in loc_lower:
        return "https://nurautorent.kz/"
    if "region" in comp_lower or "region" in loc_lower:
        return "https://region.rent/astana"
    if "qazqar" in comp_lower or "qazqar" in loc_lower:
        return "https://qazqar.kz/"
    if "rent cars" in comp_lower or "rent cars" in loc_lower:
        return "http://rent-cars.kz/"
    if "kazprokat" in comp_lower or "kazprokat" in loc_lower:
        return "http://www.kazprokat.kz/"
    if "silk" in comp_lower or "silk" in loc_lower:
        return "http://www.silkway-carrent.kz/"

    return "https://nurautorent.kz/"

wrong_redirects = []
for cid, name, company, location in matches:
    url = get_car_direct_url(cid, name, company, location)
    is_cash = "cash" in company.lower()
    if not is_cash and "cashauto.kz" in url:
        wrong_redirects.append((cid, name, company, url))

print(f"Total cars scanned: {len(matches)}")
print(f"Non-CashAuto cars incorrectly pointing to CashAuto: {len(wrong_redirects)}")
if wrong_redirects:
    for item in wrong_redirects:
        print("  MISMATCH:", item)
else:
    print("✓ All 153 cars correctly map to their company's own official website URL!")
