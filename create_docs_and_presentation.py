import os
import docx
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

import pptx
from pptx import Presentation
from pptx.util import Inches as PtInches, Pt as PtFont
from pptx.enum.text import PP_ALIGN
from pptx.dml.color import RGBColor as PtRGBColor

def create_word_document(filename):
    doc = Document()

    # Page Margins
    for section in doc.sections:
        section.top_margin = Inches(1.0)
        section.bottom_margin = Inches(1.0)
        section.left_margin = Inches(1.0)
        section.right_margin = Inches(1.0)

    # Styles
    style_normal = doc.styles['Normal']
    style_normal.font.name = 'Calibri'
    style_normal.font.size = Pt(11)
    style_normal.font.color.rgb = RGBColor(0x1E, 0x29, 0x3B)

    # Title
    title_p = doc.add_paragraph()
    title_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    title_run = title_p.add_run("Smart CarShare — Техническая Документация и Архитектура")
    title_run.font.size = Pt(22)
    title_run.font.bold = True
    title_run.font.color.rgb = RGBColor(0x0F, 0x17, 0x2A)

    sub_p = doc.add_paragraph()
    sub_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    sub_run = sub_p.add_run("Полное техническое описание мобильного агрегатора каршеринга и автопроката")
    sub_run.font.size = Pt(13)
    sub_run.font.italic = True
    sub_run.font.color.rgb = RGBColor(0x64, 0x74, 0x8B)

    doc.add_paragraph() # Spacer

    # Section 1
    h1 = doc.add_heading("1. Обзор проекта и Архитектура", level=1)
    h1.style.font.color.rgb = RGBColor(0x02, 0x84, 0xC7)

    doc.add_paragraph(
        "Smart CarShare — это современное мобильное приложение на платформе Android, выступающее в роли единого "
        "агрегатора прокатных компаний и услуг каршеринга в Казахстане (Астана и Алматы). Приложение объединяет "
        "8 сертифицированных прокатных партнеров и каталог из 153 автомобилей."
    )

    p_stack = doc.add_paragraph()
    p_stack.add_run("Технологический стек проекта:\n").bold = True
    p_stack.add_run("• Язык разработки: ").bold = True
    p_stack.add_run("Kotlin 2.0+ (корутины, StateFlow, реактивные потоки).\n")
    p_stack.add_run("• Пользовательский интерфейс: ").bold = True
    p_stack.add_run("Jetpack Compose (Material Design 3, декларативный UI).\n")
    p_stack.add_run("• Архитектурный паттерн: ").bold = True
    p_stack.add_run("MVVM (Model-View-ViewModel).\n")
    p_stack.add_run("• Облачная база данных: ").bold = True
    p_stack.add_run("Firebase Firestore (Real-Time Snapshot Listener).\n")
    p_stack.add_run("• ИИ-Нейросеть: ").bold = True
    p_stack.add_run("Google Gemini 1.5 Flash SDK (com.google.ai.client.generativeai).\n")
    p_stack.add_run("• Авторизация & OTP Email: ").bold = True
    p_stack.add_run("Firebase Auth + EmailJS API + Brevo SMTP REST API.\n")
    p_stack.add_run("• Фоновый Парсер: ").bold = True
    p_stack.add_run("Python 3 + BeautifulSoup4 + REST Firestore Sync.\n")

    # Section 2
    h2 = doc.add_heading("2. Структура Модулей и Файлов Проекта", level=1)
    h2.style.font.color.rgb = RGBColor(0x02, 0x84, 0xC7)

    table = doc.add_table(rows=1, cols=3)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr_cells = table.rows[0].cells
    hdr_cells[0].text = 'Каталог / Модуль'
    hdr_cells[1].text = 'Файлы'
    hdr_cells[2].text = 'Назначение и Функционал'

    for cell in hdr_cells:
        for paragraph in cell.paragraphs:
            for run in paragraph.runs:
                run.font.bold = True
                run.font.color.rgb = RGBColor(0xFF, 0xFF, 0xFF)
        shading_elm = OxmlElement('w:shd')
        shading_elm.set(qn('w:val'), 'clear')
        shading_elm.set(qn('w:color'), 'auto')
        shading_elm.set(qn('w:fill'), '0284C7')
        cell._tc.get_or_add_tcPr().append(shading_elm)

    file_data = [
        ("data/", "Car.kt, CompanyData.kt, RentalViewModel.kt, Lang.kt", "Модели данных авто, фильтрация по 8 параметрам, прямые ссылки getCarDirectUrl(), Realtime Listener"),
        ("data/model/", "User.kt, FirestoreModels.kt, Company.kt", "Модели пользователей (LocalUser), документам Firestore (FirestoreUser) и компаний"),
        ("data/repository/", "Authrepository.kt, EmailSender.kt, GeminiAiService.kt, FirestoreCompanyRepository.kt", "Авторизация, загрузка Base64 аваторов, отправка 4-значных OTP кодов на Email, ИИ-ассистент Gemini"),
        ("navigation/", "AppNav.kt", "Граф навигации Jetpack Navigation Compose, нижняя плавающая панель навигации FloatingGlassBottomBar"),
        ("ui/screens/", "HomeScreen.kt, CarDetailScreen.kt, ChatScreen.kt, ProfileScreen.kt, RegisterScreen.kt, FavoritesScreen.kt", "Экраны каталога, фильтров, карточки авто с кнопкой перехода на сайт, ИИ-чата, профиля, регистрации и Избранного"),
        ("scraper/", "stealth_scraper.py, requirements.txt", "Фоновый скрипт парсинга сайтов прокатов, извлечение цен, фото и directUrl в Firestore")
    ]

    for row_item in file_data:
        row_cells = table.add_row().cells
        row_cells[0].text = row_item[0]
        row_cells[1].text = row_item[1]
        row_cells[2].text = row_item[2]

    doc.add_paragraph() # Spacer

    # Section 3
    h3 = doc.add_heading("3. Подробное описание главных возможностей", level=1)
    h3.style.font.color.rgb = RGBColor(0x02, 0x84, 0xC7)

    p_features = doc.add_paragraph()
    p_features.add_run("1. Маршрутизация на сайты компаний (Direct URL Booking):\n").bold = True
    p_features.add_run("Каждая карточка авто на экране CarDetailScreen снабжена главной кнопкой «Открыть авто на сайте компании ➔». Клик автоматически открывает точную страницу бронирования на официальном сайте партнера (CashAuto, Sodex, NurAuto, RegionRent, QazQar, RentCars, Kazprokat, SilkWay).\n\n")
    p_features.add_run("2. Генеративный ИИ-Консультант Gemini 1.5 Flash:\n").bold = True
    p_features.add_run("ИИ в чате имеет 100% доступ ко всем 153 авто, правилам аренды (возраст 21+, стаж 2+ года), компаниям, контактам 2GIS и профилю пользователя. Подбирает авто под жизненные ситуации (Боровое, бизнес, свадьбы, семейные поездки) и выводит карточки машин прямо в чат.\n\n")
    p_features.add_run("3. Синхронизация в Реальном Времени:\n").bold = True
    p_features.add_run("При изменении парка машин на сайтах партнеров фоновый парсер stealth_scraper.py обновляет данные в Firestore, а мобильное приложение мгновенно перерисовывает каталог на экране без перезапуска.\n\n")
    p_features.add_run("4. Сохранение Аватара и Языка:\n").bold = True
    p_features.add_run("Аватар пользователя сжимается и кодируется в Base64 JPEG Data URL, сохраняясь в Firestore users/{uid}. Выбранный язык интерфейса (KZ / RU) сохраняется в облаке и применяется при каждом входе.\n")

    doc.save(filename)
    print(f"✓ Word document successfully saved: {filename}")

def create_powerpoint_presentation(filename):
    prs = Presentation()
    prs.slide_width = PtInches(13.333)
    prs.slide_height = PtInches(7.5)

    blank_layout = prs.slide_layouts[6]

    slides_data = [
        {
            "title": "Smart CarShare",
            "subtitle": "Мобильный агрегатор автопроката и каршеринга в Казахстане\nПрезентация архитектуры и технологий",
            "bullets": []
        },
        {
            "title": "Проблема и Инновационное Решение",
            "subtitle": "Как Smart CarShare объединяет рынок проката",
            "bullets": [
                "Проблема: Рынок проката разрознен, клиентам приходится искать авто на 10 разных сайтах.",
                "Решение: Единый агрегатор Smart CarShare объединяет 8 компаний-партнёров и 153 автомобиля.",
                "Партнеры: Cash Auto Rent, Nur Auto Rent, Region Rent, QazQar, Sodex, Rent Cars Kz, Kazprokat, Silk Way.",
                "Главная фича: Прямой переход на официальный сайт авто по кнопке «Открыть авто на сайте компании ➔»."
            ]
        },
        {
            "title": "Архитектура и Технологический Стек",
            "subtitle": "Передовые технологии разработки под Android",
            "bullets": [
                "Язык & UI: Kotlin 2.0+ & Jetpack Compose + Material Design 3 (100% декларативный интерфейс).",
                "Архитектурный паттерн: MVVM (Model-View-ViewModel) + StateFlow / Compose State.",
                "Облачная БД: Firebase Firestore (Realtime Snapshot Listener для мгновенного обновления).",
                "ИИ-Интеграция: Google Gemini 1.5 Flash SDK для умных диалогов и подбора машин.",
                "Безопасность & OTP: 4-значный код подтверждения на Email (EmailJS & Brevo API)."
            ]
        },
        {
            "title": "Умный Поиск и Фильтрация авто",
            "subtitle": "Фильтрация каталога по 8 ключевым параметрам",
            "bullets": [
                "По компании: Выбор любого из 8 сертифицированных партнеров.",
                "По классу: Эконом, Комфорт, Комфорт+, Бизнес, Lux.",
                "По типу кузова (12 типов): Седан, Кроссовер, Внедорожник, Минивэн, Пикап, Кабриолет, Купе и др.",
                "По КПП и Топливу: Автомат/Механика/Редуктор; Бензин/Дизель/Электр/Гибрид.",
                "Сортировка по цене: «Сначала дешевле» / «Сначала дороже»."
            ]
        },
        {
            "title": "Генеративный ИИ-Консультант Gemini",
            "subtitle": "Персональный ИИ-помощник 24/7 с глубоким контекстом",
            "bullets": [
                "100% Знание Приложения: Знает все 153 авто, правила 21+/2+, залоги, контакты и филиалы 2GIS.",
                "Понимание Жизненных Ситуаций: Понимает запросы «на Боровое с семьей», «на свадьбу», «для бизнеса».",
                "Разговорный стиль: Понимает сленг, опечатки, названия марок («крузак», «камри 75», «кобальт»).",
                "Интерактивность: Выводит прямые ссылки на сайты и рекомендуемые карточки авто прямо в чат."
            ]
        },
        {
            "title": "Профиль Пользователя и Облачная Синхронизация",
            "subtitle": "Персонализация, Безопасность и Сохранение данных",
            "bullets": [
                "Base64 Аватар: Фото пользователя конвертируется в Base64 JPEG Data URL и сохраняется в Firestore.",
                "Синхронизация Языка: Переключение KZ / RU сохраняется в облачном профиле пользователя.",
                "Избранное в Облаке: Понравившиеся авто сохраняются в Firestore и доступны при переустановке.",
                "Безопасный Вход: SHA-256 хеширование паролей + OTP подтверждение Email."
            ]
        },
        {
            "title": "Фоновый Парсинг и Автосинхронизация",
            "subtitle": "Автоматическое поддержание 100% актуальности каталога",
            "bullets": [
                "Python Stealth Scraper: Фоновый скрипт stealth_scraper.py сканирует сайты прокатов.",
                "Извлечение данных: Парсит название, год, официальное фото, цены и прямую ссылку directUrl.",
                "Firestore REST Sync: Автоматически обновляет коллекцию компаний в облачной БД.",
                "Realtime UI: Приложение мгновенно перерисовывает карточки авто у всех пользователей."
            ]
        },
        {
            "title": "Заключение и Перспективы Развития",
            "subtitle": "Готовый к масштабированию продукт",
            "bullets": [
                "Высокая готовность: Стабильный билд, 0 ошибок сборки, выверенная база 153 авто.",
                "Выгрузка в Git: Исходный код выгружен в GitHub репозиторий (Kataleg/SmartCarShare).",
                "Перспективы: Подключение онлайн-оплаты Kaspi Pay, расширение городов (Шымкент, Караганда) и добавление новых автопарков."
            ]
        }
    ]

    for data in slides_data:
        slide = prs.slides.add_slide(blank_layout)

        # Background
        bg = slide.shapes.add_shape(1, 0, 0, PtInches(13.333), PtInches(7.5)) # Rectangle
        bg.fill.solid()
        bg.fill.fore_color.rgb = PtRGBColor(15, 23, 42) # Slate 900
        bg.line.color.rgb = PtRGBColor(15, 23, 42)

        # Title
        tb_title = slide.shapes.add_textbox(PtInches(0.8), PtInches(0.6), PtInches(11.7), PtInches(1.2))
        tf_title = tb_title.text_frame
        tf_title.word_wrap = True
        p_title = tf_title.paragraphs[0]
        p_title.text = data["title"]
        p_title.font.size = PtFont(32)
        p_title.font.bold = True
        p_title.font.color.rgb = PtRGBColor(2, 132, 199) # Sky 600

        # Subtitle
        if data["subtitle"]:
            p_sub = tf_title.add_paragraph()
            p_sub.text = data["subtitle"]
            p_sub.font.size = PtFont(16)
            p_sub.font.color.rgb = PtRGBColor(148, 163, 184) # Slate 400

        # Bullets
        if data["bullets"]:
            tb_bullets = slide.shapes.add_textbox(PtInches(0.8), PtInches(2.0), PtInches(11.7), PtInches(4.8))
            tf_bullets = tb_bullets.text_frame
            tf_bullets.word_wrap = True

            for idx, bullet in enumerate(data["bullets"]):
                p_bullet = tf_bullets.add_paragraph() if idx > 0 else tf_bullets.paragraphs[0]
                p_bullet.text = bullet
                p_bullet.font.size = PtFont(18)
                p_bullet.font.color.rgb = PtRGBColor(241, 245, 249) # Slate 100
                p_bullet.space_after = PtFont(14)

    prs.save(filename)
    print(f"✓ PowerPoint presentation successfully saved: {filename}")

if __name__ == "__main__":
    out_dir = r"C:\Users\boss4\Downloads\Smart-CarShare-main"
    word_file = os.path.join(out_dir, "Smart_CarShare_Architecture_and_Documentation.docx")
    pptx_file = os.path.join(out_dir, "Smart_CarShare_Presentation.pptx")

    create_word_document(word_file)
    create_powerpoint_presentation(pptx_file)
