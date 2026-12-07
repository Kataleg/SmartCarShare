# 🕵️ Smart CarShare - Stealth Auto-Scraper

Автономный бесшумный парсер для сбора данных с сайтов прокатных компаний (цены, фото, характеристики и **прямые ссылки на автомобили `directUrl`**) с авто-синхронизацией в **Firebase Firestore**.

---

### 🌟 Особенности скрипта
1. **100% незаметность (Stealth Mode):**  
   - Имитирует случайные браузеры (`User-Agent` Chrome, Safari, Edge на Windows/Mac/iOS/Android).
   - Паузы с рандомным интервалом (3–8 секунд), как при обычном чтении сайта человеком.
   - Не делает частых аномальных запросов.

2. **Прямые ссылки (`directUrl`):**  
   - Находит точную страницу конкретной машины на сайте компании.
   - Записывает прямую ссылку в Firestore (`directUrl`), чтобы в мобильном приложении кнопка **«Перейти к этому авто на сайте компании»** сразу открывала эту машину.

3. **Авто-синхронизация с мобильным приложением:**  
   - Обновляет коллекции в Firestore `smartcarshare`. Приложение моментально подтягивает свежие цены и автомобили.

---

### 🚀 Запуск скрипта

#### 1. Установка зависимостей
```bash
cd scraper
pip install -r requirements.txt
```

#### 2. Запуск вручную
```bash
python stealth_scraper.py
```

---

### ☁️ Автоматический запуск 24/7 в облаке (Бесплатно)

Вы можете настроить бесплатный запуск парсера по расписанию (например, каждый час):

#### Вариант A: GitHub Actions (Рекомендуемый, 100% бесплатно)
Создайте файл `.github/workflows/scraper.yml`:
```yaml
name: Run Stealth Scraper
on:
  schedule:
    - cron: '0 */2 * * *' # Запуск каждые 2 часа
  workflow_dispatch:

jobs:
  scrape:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-python@v4
        with:
          python-version: '3.10'
      - run: pip install -r scraper/requirements.txt
      - run: python scraper/stealth_scraper.py
```

#### Вариант B: Cloud Cron (Render / Railway / Replit)
Запустите `python scraper/stealth_scraper.py` на любом бесплатном Python-хостинге по таймеру.
