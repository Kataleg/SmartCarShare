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
from pptx.dml.color import RGBColor as PtRGBColor

def create_kz_word_document(filename):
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
    title_run = title_p.add_run("Smart CarShare — Техникалық Құжаттама мен Архитектура")
    title_run.font.size = Pt(22)
    title_run.font.bold = True
    title_run.font.color.rgb = RGBColor(0x0F, 0x17, 0x2A)

    sub_p = doc.add_paragraph()
    sub_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    sub_run = sub_p.add_run("Қазақстандағы ең ірі каршеринг пен автопрокат агрегаторының толық сипаттамасы")
    sub_run.font.size = Pt(13)
    sub_run.font.italic = True
    sub_run.font.color.rgb = RGBColor(0x64, 0x74, 0x8B)

    doc.add_paragraph() # Spacer

    # Section 1
    h1 = doc.add_heading("1. Жобаға шолу және Архитектура", level=1)
    h1.style.font.color.rgb = RGBColor(0x02, 0x84, 0xC7)

    doc.add_paragraph(
        "Smart CarShare — бұл Қазақстанның (Астана мен Алматы) автопрокат компаниялары мен каршеринг қызметтерін "
        "бір платформаға біріктіретін заманауи Android мобильді қосымшасы. Сервис 8 ресми серіктес компанияны "
        "және 153 көліктен тұратын ортақ автопаркті қамтиды."
    )

    p_stack = doc.add_paragraph()
    p_stack.add_run("Жобаның технологиялық стегі:\n").bold = True
    p_stack.add_run("• Бағдарламалау тілі: ").bold = True
    p_stack.add_run("Kotlin 2.0+ (корутиналар, StateFlow, реактивті ағындар).\n")
    p_stack.add_run("• Пайдаланушы интерфейсі: ").bold = True
    p_stack.add_run("Jetpack Compose (Material Design 3, декларативті UI).\n")
    p_stack.add_run("• Архитектуралық паттерн: ").bold = True
    p_stack.add_run("MVVM (Model-View-ViewModel).\n")
    p_stack.add_run("• Деректер қоры (Облако): ").bold = True
    p_stack.add_run("Firebase Firestore (Real-Time Snapshot Listener арқылы лезде жаңарту).\n")
    p_stack.add_run("• ЖИ-Нейрожелі: ").bold = True
    p_stack.add_run("Google Gemini 1.5 Flash SDK (com.google.ai.client.generativeai).\n")
    p_stack.add_run("• Аутентификация & OTP Email: ").bold = True
    p_stack.add_run("Firebase Auth + EmailJS API + Brevo SMTP REST API.\n")
    p_stack.add_run("• Фонолық Парсер: ").bold = True
    p_stack.add_run("Python 3 + BeautifulSoup4 + REST Firestore Sync.\n")

    # Section 2
    h2 = doc.add_heading("2. Файлдар мен Модульдер құрылымы", level=1)
    h2.style.font.color.rgb = RGBColor(0x02, 0x84, 0xC7)

    table = doc.add_table(rows=1, cols=3)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr_cells = table.rows[0].cells
    hdr_cells[0].text = 'Қапшық / Модуль'
    hdr_cells[1].text = 'Файлдар'
    hdr_cells[2].text = 'Міндеті мен Атқаратын қызметі'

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
        ("data/", "Car.kt, CompanyData.kt, RentalViewModel.kt, Lang.kt", "Көлік деректері, 8 параметр бойынша фильтр, тікелей сілтемелер getCarDirectUrl(), Realtime Listener"),
        ("data/model/", "User.kt, FirestoreModels.kt, Company.kt", "Пайдаланушы (LocalUser), Firestore құжаттары (FirestoreUser) және серіктестер модельдері"),
        ("data/repository/", "Authrepository.kt, EmailSender.kt, GeminiAiService.kt, FirestoreCompanyRepository.kt", "Авторизация, Base64 аватар жүктеу, Email-ге 4 таңбалы OTP код жіберу, Gemini ЖИ-ассистенті"),
        ("navigation/", "AppNav.kt", "Jetpack Navigation Compose навигация графы, төменгі жылжымалы әйнек панель FloatingGlassBottomBar"),
        ("ui/screens/", "HomeScreen.kt, CarDetailScreen.kt, ChatScreen.kt, ProfileScreen.kt, RegisterScreen.kt, FavoritesScreen.kt", "Каталог, фильтрлер, сайтқа өту батырмасы бар көлік карточкасы, ЖИ-чат, профиль және Таңдаулылар экраны"),
        ("scraper/", "stealth_scraper.py, requirements.txt", "Прокат сайттарын фонолық сканерлеу, баға, фото мен directUrl-ді Firestore-ға жүктеу")
    ]

    for row_item in file_data:
        row_cells = table.add_row().cells
        row_cells[0].text = row_item[0]
        row_cells[1].text = row_item[1]
        row_cells[2].text = row_item[2]

    doc.add_paragraph() # Spacer

    # Section 3
    h3 = doc.add_heading("3. Негізгі қызметтер мен Фичалар", level=1)
    h3.style.font.color.rgb = RGBColor(0x02, 0x84, 0xC7)

    p_features = doc.add_paragraph()
    p_features.add_run("1. Серіктес сайттарға бағыттау (Direct URL Booking):\n").bold = True
    p_features.add_run("CarDetailScreen экранындағы басты сары «Көлікті сайттан ашу ➔» батырмасы car.getCarDirectUrl() әдісін шақырады. Бұл батырма пайдаланушыны компанияның (CashAuto, Sodex, NurAuto, RegionRent, QazQar, RentCars, Kazprokat, SilkWay) ресми сайтындағы осы көліктің жеке парақшасына лезде бағыттайды.\n\n")
    p_features.add_run("2. Генеративті ЖИ-Консультант Gemini 1.5 Flash:\n").bold = True
    p_features.add_run("Чаттағы ЖИ GenerativeModel('gemini-1.5-flash', apiKey) модулін қолданады және сөйлесу контекстін жадында сақтайды (model.startChat). Ол сленгтерді, қате жазылған сөздерді («камри 75», «крузак», «кобальт», «Боровоеға», «тойға») түсініп, өмірлік ситуацияларға сай автоларды ұсынады.\n\n")
    p_features.add_run("3. Нақты уақыттағы синхронизация (Realtime Sync):\n").bold = True
    p_features.add_run("Фонолық парсер stealth_scraper.py сайттардағы өзгерістерді бақылап, Firestore дерекқорын жаңартады. Приложение addSnapshotListener арқылы өзгерістерді іліп алып, экрандағы каталогты қайта жүктеусіз лезде жаңартады.\n\n")
    p_features.add_run("4. Профильдегі Аватар мен Тілді Облакода сақтау:\n").bold = True
    p_features.add_run("Пайдаланушы аватары Base64 JPEG Data URL түрінде сығылып, Firestore users/{uid} құжатына жазылады. Таңдалған тіл (KZ / RU) профильде сақталады.\n")

    doc.save(filename)
    print(f"✓ Kazakh Word document successfully saved: {filename}")

def create_kz_powerpoint_presentation(filename):
    prs = Presentation()
    prs.slide_width = PtInches(13.333)
    prs.slide_height = PtInches(7.5)

    blank_layout = prs.slide_layouts[6]

    slides_data = [
        {
            "title": "Smart CarShare",
            "subtitle": "Қазақстандағы автопрокат пен каршеринг мобильді агрегаторы\nАрхитектура мен технологиялар презентациясы",
            "bullets": []
        },
        {
            "title": "Проблема және Инновациялық Шешім",
            "subtitle": "Smart CarShare прокат нарығын қалай біріктіреді",
            "bullets": [
                "Проблема: Прокат нарығы шашыраңқы, клиенттерге авто іздеу үшін 10 түрлі сайтты қарауға тура келеді.",
                "Шешім: Smart CarShare агрегаторы 8 серіктес компанияны және 153 көлікті бір қосымшаға жинады.",
                "Серіктестер: Cash Auto Rent, Nur Auto Rent, Region Rent, QazQar, Sodex, Rent Cars Kz, Kazprokat, Silk Way.",
                "Басты фича: «Көлікті сайттан ашу ➔» батырмасы арқылы тура ресми парақшаға өту."
            ]
        },
        {
            "title": "Архитектура және Технологиялар Стегі",
            "subtitle": "Android әзірлеудегі ең заманауи құралдар",
            "bullets": [
                "Тіл & UI: Kotlin 2.0+ & Jetpack Compose + Material Design 3 (100% декларативті UI).",
                "Паттерн: MVVM (Model-View-ViewModel) + StateFlow / Compose State.",
                "Облако: Firebase Firestore (Realtime Snapshot Listener арқылы лезде жаңарту).",
                "ЖИ-Интеграция: Акылды диалог пен көлік таңдауға арналған Google Gemini 1.5 Flash SDK.",
                "Қауіпсіздік & OTP: Email-ге 4 таңбалы растау кодын жіберу (EmailJS & Brevo API)."
            ]
        },
        {
            "title": "Көліктерді Ыңғайлы Издеу және Фильтрлеу",
            "subtitle": "Каталогты 8 негізгі параметр бойынша сұрыптау",
            "bullets": [
                "Компания бойынша: 8 ресми серіктестің кез келгенін таңдау.",
                "Класс бойынша: Эконом, Комфорт, Комфорт+, Бизнес, Lux.",
                "Шасси түрі бойынша (12 түр): Седан, Кроссовер, Внедорожник, Минивэн, Пикап, Кабриолет, Купе т.б.",
                "КПП мен Отын бойынша: Автомат/Механика/Редуктор; Бензин/Дизель/Электр/Гибрид.",
                "Баға бойынша сұрыптау: «Арзаннан» / «Қымбаттан»."
            ]
        },
        {
            "title": "Генеративті ЖИ-Консультант Gemini",
            "subtitle": "Терең контекстті түсінетін дербес ЖИ-көмекші 24/7",
            "bullets": [
                "Толық Білім Базасы: 153 автоны, 21+/2+ ережелерін, залогты, контактылар мен 2GIS-ті біледі.",
                "Өмірлік Ситуацияларды Түсіну: «Боровоеға отбасымен», «тойға», «бизнес кездесуге» сұраныстарды талдайды.",
                "Сөйлесу Стили: Сленгтерді, қате жазылған сөздерді түсінеді («крузак», «камри 75», «кобальт»).",
                "Интерактивтілік: Ресми сайт сілтемелері мен ұсынылған авто карточкаларын чатқа шығарады."
            ]
        },
        {
            "title": "Профиль және Облакода Деректерді Cақтау",
            "subtitle": "Персонализация, Қауіпсіздік және Синхронизация",
            "bullets": [
                "Base64 Аватар: Пайдаланушы фотосы Base64 JPEG Data URL болып Firestore-да сақталады.",
                "Тілді Cинхрондау: KZ / RU тілін таңдау облакодағы профильде сақталады.",
                "Таңдаулылар (Favorites): Ұнаған автолар Firestore-да сақталып, қайта жүктегенде жоғалмайды.",
                "Қауіпсіз кіру: Парольдерді SHA-256 хештеу + Email OTP арқылы растау."
            ]
        },
        {
            "title": "Фонолық Парсинг және Автосинхронизация",
            "subtitle": "Каталогтың 100% өзектілігін камтамасыз ету",
            "bullets": [
                "Python Stealth Scraper: Фонолық stealth_scraper.py скрипті прокат сайттарын сканерлейді.",
                "Деректерді жинау: Модельді, жылды, ресми фотоны, бағаны және directUrl сілтемесін жинайды.",
                "Firestore REST Sync: Деректерді облакодағы компаниялар коллекциясына жаңартады.",
                "Realtime UI: Приложение барлық пайдаланушыларда карточкаларды лезде қайта сызады."
            ]
        },
        {
            "title": "Қорытынды және Даму Перспективалары",
            "subtitle": "Масштабтауға дайын сапалы өнім",
            "bullets": [
                "Жоғары Дайындық: Тұрақты билд, 0 қателік, 153 автодан тұратын нақты каталог.",
                "GitHub-қа жүктеу: Бастапқы код GitHub репозиториіне (Kataleg/SmartCarShare) выгрузка жасалды.",
                "Перспективалар: Kaspi Pay арқылы онлайн төлемді қосу, жаңа қалалар мен автопарктерді біріктіру."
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
    print(f"✓ Kazakh PowerPoint presentation successfully saved: {filename}")

if __name__ == "__main__":
    out_dir = r"C:\Users\boss4\Downloads\Smart-CarShare-main"
    word_file = os.path.join(out_dir, "Smart_CarShare_Кужаттамасы_KZ.docx")
    pptx_file = os.path.join(out_dir, "Smart_CarShare_Презентациясы_KZ.pptx")

    create_kz_word_document(word_file)
    create_kz_powerpoint_presentation(pptx_file)
