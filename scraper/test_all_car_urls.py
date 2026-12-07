import re

with open(r'../app/src/main/java/kz/smartcarshare/app/data/Car.kt', 'r', encoding='utf-8') as f:
    content = f.read()

sample_cars_block = content.split('val sampleCars = listOf(')[1]

# Extract all Car(...) declarations
car_pattern = re.compile(r'Car\(\s*(\d+),\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)"')
matches = car_pattern.findall(sample_cars_block)

company_websites = {
    "CashAuto": "https://cashauto.kz/ru/",
    "CashAuto Minivan": "https://cashauto.kz/ru/",
    "CashAuto Moto": "https://cashauto.kz/ru/",
    "Nur Auto Rent": "https://nurautorent.kz/",
    "Region Rent": "https://region.rent/astana",
    "QazQar": "https://qazqar.kz/",
    "Sodex": "http://sodex.kz/",
    "Rent Cars Kz": "http://rent-cars.kz/",
    "Kazprokat": "http://www.kazprokat.kz/",
    "Silk Way Car Rent": "http://www.silkway-carrent.kz/"
}

cashauto_cars_wrongly_assigned = []

for cid, name, company, location in matches:
    is_cash_company = "cash" in company.lower()

    # Check if target site is wrongly cashauto for non-cash company
    if not is_cash_company:
        expected_site = company_websites.get(company, "UNKNOWN")
        if "cashauto" in expected_site.lower():
            cashauto_cars_wrongly_assigned.append((cid, name, company))

print(f"Non-CashAuto cars pointing to CashAuto: {len(cashauto_cars_wrongly_assigned)}")
for item in cashauto_cars_wrongly_assigned:
    print(" ", item)
