import re

with open(r'../app/src/main/java/kz/smartcarshare/app/data/Car.kt', 'r', encoding='utf-8') as f:
    content = f.read()

# Match listOf(...) inside Car(...)
tag_matches = re.findall(r'listOf\(([^)]+)\)', content)

body_terms = set()
for t in tag_matches:
    parts = [p.strip(' "\n') for p in t.split(',')]
    for p in parts:
        if p in ["Седан", "Хэтчбек", "Кроссовер", "Внедорожник", "Кабриолет", "Пикап", "Минивэн", "Мото", "Скутер", "Универсал", "Купе", "Лифтбек", "Фургон", "Микроавтобус", "Родстер", "Мускулкар", "SUV", "4WD"]:
            body_terms.add(p)

print("Body terms found in tags:", sorted(list(body_terms)))
