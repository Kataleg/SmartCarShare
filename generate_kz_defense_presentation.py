import os
import pptx
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.enum.text import PP_ALIGN
from pptx.dml.color import RGBColor

def create_kz_defense_presentation(filename):
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)

    blank_layout = prs.slide_layouts[6]

    # Color Palette - Dark IT Theme
    C_NAVY_BG = RGBColor(15, 23, 42)       # #0F172A (Deep Slate Navy)
    C_SURFACE = RGBColor(30, 41, 59)       # #1E293B (Card Container)
    C_SURFACE_LIGHT = RGBColor(51, 65, 85) # #334155 (Sub Card)
    C_SKY_BLUE = RGBColor(2, 132, 199)     # #0284C7 (Primary Accent)
    C_AMBER = RGBColor(245, 158, 11)       # #F59E0B (Highlight Accent)
    C_ICE = RGBColor(56, 189, 248)         # #38BDF8 (Light Accent)
    C_TEXT_HI = RGBColor(248, 250, 252)    # #F8FAFC (High Contrast White)
    C_TEXT_MID = RGBColor(148, 163, 184)   # #94A3B8 (Soft Text)

    slides_content = [
        # Slide 1: Cover
        {
            "type": "cover",
            "title": "Smart CarShare",
            "tagline": "Қазақстандағы автопрокат пен каршеринг агрегаторы",
            "meta": "Дипломдық жобаны қорғау презентациясы · Android (Kotlin & Compose)"
        },
        # Slide 2: Problem & Solution
        {
            "type": "cards_2",
            "title": "1. Жобаның Мақсаты мен Шешетін Проблемасы",
            "subtitle": "Автопрокат нарығындағы бытыраңқылықты жою",
            "card1_title": "❌ Нарықтағы проблема",
            "card1_body": [
                "• Клиенттерге авто іздеу үшін 10 түрлі сайтты қарауға тура келеді.",
                "• Прокаттарда бағалардың тұрақсыздығы және залог шарттарының жабықтығы.",
                "• Машина таңдау мен брондауға 2-3 сағат уақыт жоғалту."
            ],
            "card2_title": "🚀 Smart CarShare Шешімі",
            "card2_body": [
                "• 8 прокат компаниясы (CashAuto, Sodex, QazQar т.б.) БІР қосымшада біріктірілді.",
                "• 153 нақты көліктің каталогы, ашық бағалар мен фотолар.",
                "• Сары «Көлікті сайттан ашу ➔» батырмасымен тура прокат сайтына БІР кликпен өту."
            ]
        },
        # Slide 3: Tech Stack
        {
            "type": "cards_3",
            "title": "2. Толық Технологиялық Стек",
            "subtitle": "Android әзірлеудегі заманауи архитектура мен кітапханалар",
            "c1_title": "📱 UI & Architecture",
            "c1_text": "• Kotlin 2.0+ (Coroutines, StateFlow)\n• Jetpack Compose & Material Design 3\n• MVVM Паттерні\n• Navigation Compose (AppNav.kt)",
            "c2_title": "☁️ Cloud DB & Network",
            "c2_text": "• Firebase Firestore (Realtime Listener)\n• Firebase Auth (Аутентификация)\n• Coil (Суреттерді асинхронды жүктеу)\n• Gson (JSON сериализация)",
            "c3_title": "🧠 ЖИ & Сети",
            "c3_text": "• Google Gemini 1.5 Flash SDK\n• EmailJS & Brevo API (4 таңбалы OTP)\n• Python Stealth Scraper (stealth_scraper.py)"
        },
        # Slide 4: Architecture Diagram
        {
            "type": "vis_left",
            "title": "3. Қосымшаның Архитектуралық Схемасы",
            "subtitle": "Clean Architecture & 4 Негізгі Қабат (Layers)",
            "vis_box_title": "🖼 [ВИЗУАЛ: 1-ші Схема Скриншоты]",
            "vis_box_desc": "Осы жерге Архитектуралық диаграмма суретін орналастырыңыз\n(UI -> ViewModel -> Repository -> Data Source)",
            "bullets": [
                "1. UI Layer (Compose): 6 басты экран (HomeScreen, CarDetailScreen, ChatScreen, ProfileScreen, RegisterScreen, FavoritesScreen).",
                "2. ViewModel Layer: RentalViewModel & RegisterViewModel біздің бизнес-логика мен реактивті UI күйін басқарады.",
                "3. Repository Layer: AuthRepository, GeminiAiService, EmailSender, FirestoreCompanyRepository деректер ағынын абстракциялайды.",
                "4. Data Layer: Firebase Firestore, Auth, Gemini API, Brevo API және фонолық Python Stealth Scraper."
            ]
        },
        # Slide 5: User Flow & Sequence Diagram
        {
            "type": "vis_left",
            "title": "4. Пайдаланушы Сценарийі (User Flow & Sequence)",
            "subtitle": "Көлікті таңдаудан сайтта ашуға дейінгі капот астындағы жол",
            "vis_box_title": "🖼 [ВИЗУАЛ: 2-ші Схема Скриншоты]",
            "vis_box_desc": "Осы жерге Sequence Diagram диаграмма суретін орналастырыңыз\n(User -> HomeScreen -> RentalVM -> CarDetailScreen -> getCarDirectUrl -> Intent -> Сайт)",
            "bullets": [
                "1. Пайдаланушы HomeScreen-де фильтр қолданады -> RentalViewModel.filteredCars лезде қайта есептейді.",
                "2. Көлікті таңдағанда -> Навигация CarDetailScreen-ге өтеді.",
                "3. «Көлікті сайттан ашу ➔» батырмасын басқанда -> car.getCarDirectUrl() нақты URL қалыптастырады.",
                "4. Android OS Intent.ACTION_VIEW арқылы прокаттың ресми сайтындағы осы машинаның карточкасын ашады."
            ]
        },
        # Slide 6: Navigation & Data Models
        {
            "type": "vis_left",
            "title": "5. Навигация және Деректер Модельдері",
            "subtitle": "Маршруттар графы мен негізгі сущностьтар",
            "vis_box_title": "🖼 [ВИЗУАЛ: 3-ші Схема Скриншоты]",
            "vis_box_desc": "Осы жерге Навигация және Сущностьтар диаграмма суретін орналастырыңыз\n(Routes -> Models: Car, Company, LocalUser, FirestoreRental)",
            "bullets": [
                "• Routes графы: REGISTER -> HOME <-> CHAT / PROFILE -> FAVORITES -> DETAIL.",
                "• Car Моделі: id, name, company, pricePerHour, seats, transmission, fuel, directUrl.",
                "• Company Моделі: name, websiteUrl, rating, phones, 2GIS мекенжайлары.",
                "• LocalUser & FirestoreUser: email, name, phone, Base64 JPEG аватары және KZ/RU тілі."
            ]
        },
        # Slide 7: Gemini AI Assistant
        {
            "type": "vis_left",
            "title": "6. Генеративті ЖИ-Консультант Gemini 1.5 Flash",
            "subtitle": "Барлық 153 авто мен қосымша контекстін білетін ақылды ИИ",
            "vis_box_title": "🖼 [ВИЗУАЛ: ChatScreen Скриншоты]",
            "vis_box_desc": "Осы жерге ChatScreen экранының скриншотын орналастырыңыз\n(ЖИ-чат және интерактивті авто карточкалары)",
            "bullets": [
                "• Сөйлесу сленгтерін түсінеді: «крузак», «камри 75», «кобальт», «Боровоеға», «тойға».",
                "• Өмірлік ситуацияларға авто ұсынады: загородқа (4WD), бизнеске (Camry 80), отбасыға (Staria).",
                "• Контекст жады: model.startChat арқылы бұрынғы 10 хабарламаны сақтайды.",
                "• Интерактивтілік: Жауаппен бірге авто карточкаларын [CAR_IDS: x, y] чатқа шығарады."
            ]
        },
        # Slide 8: Realtime Sync & Conclusion
        {
            "type": "cards_2",
            "title": "7. Фонолық Парсер және Қорытынды",
            "subtitle": "Каталогтың 100% өзектілігі және дайын продукт",
            "card1_title": "🤖 Python Stealth Scraper",
            "card1_body": [
                "• stealth_scraper.py прокат сайттарын сканерлейді.",
                "• Модельді, фотоны, бағаны және directUrl сілтемесін жинайды.",
                "• Firestore REST API арқылы облаконы жаңартады.",
                "• Приложение addSnapshotListener арқылы экранды ЛЕЗДЕ перерисовать етеді."
            ],
            "card2_title": "🎓 Қорғауға Дайындық",
            "card2_body": [
                "• Тұрақты билд: 0 қателік, 153 автоның нақты базасы.",
                "• GitHub репозиториі: Код Kataleg/SmartCarShare репозиториінде.",
                "• Болашағы: Kaspi Pay онлайн төлемі және Шымкент, Қарағанды қалаларына кеңею."
            ]
        }
    ]

    for data in slides_content:
        slide = prs.slides.add_slide(blank_layout)

        # Base Background
        bg = slide.shapes.add_shape(1, 0, 0, Inches(13.333), Inches(7.5))
        bg.fill.solid()
        bg.fill.fore_color.rgb = C_NAVY_BG
        bg.line.fill.background()

        if data["type"] == "cover":
            bar = slide.shapes.add_shape(1, Inches(0), Inches(0), Inches(13.333), Inches(0.15))
            bar.fill.solid()
            bar.fill.fore_color.rgb = C_AMBER
            bar.line.fill.background()

            tb = slide.shapes.add_textbox(Inches(1.0), Inches(2.2), Inches(11.333), Inches(3.5))
            tf = tb.text_frame
            tf.word_wrap = True

            p1 = tf.paragraphs[0]
            p1.text = data["title"]
            p1.font.size = Pt(54)
            p1.font.bold = True
            p1.font.color.rgb = C_AMBER
            p1.alignment = PP_ALIGN.CENTER
            p1.space_after = Pt(20)

            p2 = tf.add_paragraph()
            p2.text = data["tagline"]
            p2.font.size = Pt(22)
            p2.font.bold = True
            p2.font.color.rgb = C_TEXT_HI
            p2.alignment = PP_ALIGN.CENTER
            p2.space_after = Pt(24)

            p3 = tf.add_paragraph()
            p3.text = data["meta"]
            p3.font.size = Pt(16)
            p3.font.color.rgb = C_ICE
            p3.alignment = PP_ALIGN.CENTER

        elif data["type"] in ["cards_2", "cards_3", "vis_left"]:
            # Header
            tb_hdr = slide.shapes.add_textbox(Inches(0.8), Inches(0.4), Inches(11.733), Inches(1.2))
            tf_hdr = tb_hdr.text_frame
            tf_hdr.word_wrap = True

            p_t = tf_hdr.paragraphs[0]
            p_t.text = data["title"]
            p_t.font.size = Pt(26)
            p_t.font.bold = True
            p_t.font.color.rgb = C_AMBER

            p_sub = tf_hdr.add_paragraph()
            p_sub.text = data["subtitle"]
            p_sub.font.size = Pt(14)
            p_sub.font.color.rgb = C_TEXT_MID

            if data["type"] == "cards_2":
                col_width = Inches(5.6)
                for idx, (c_title, c_body) in enumerate([(data["card1_title"], data["card1_body"]), (data["card2_title"], data["card2_body"])]):
                    left = Inches(0.8 + idx * 6.0)
                    top = Inches(1.8)

                    card = slide.shapes.add_shape(1, left, top, col_width, Inches(4.9))
                    card.fill.solid()
                    card.fill.fore_color.rgb = C_SURFACE
                    card.line.color.rgb = C_SKY_BLUE if idx == 1 else C_SURFACE_LIGHT

                    tb_c = slide.shapes.add_textbox(left + Inches(0.3), top + Inches(0.3), col_width - Inches(0.6), Inches(4.3))
                    tf_c = tb_c.text_frame
                    tf_c.word_wrap = True

                    p_ct = tf_c.paragraphs[0]
                    p_ct.text = c_title
                    p_ct.font.size = Pt(19)
                    p_ct.font.bold = True
                    p_ct.font.color.rgb = C_ICE if idx == 1 else C_TEXT_HI
                    p_ct.space_after = Pt(14)

                    for bullet in c_body:
                        p_b = tf_c.add_paragraph()
                        p_b.text = bullet
                        p_b.font.size = Pt(14)
                        p_b.font.color.rgb = C_TEXT_HI
                        p_b.space_after = Pt(8)

            elif data["type"] == "cards_3":
                col_w = Inches(3.64)
                for idx, (c_title, c_text) in enumerate([(data["c1_title"], data["c1_text"]), (data["c2_title"], data["c2_text"]), (data["c3_title"], data["c3_text"])]):
                    left = Inches(0.8 + idx * 4.0)
                    top = Inches(1.8)

                    card = slide.shapes.add_shape(1, left, top, col_w, Inches(4.9))
                    card.fill.solid()
                    card.fill.fore_color.rgb = C_SURFACE
                    card.line.color.rgb = C_SURFACE_LIGHT

                    tb_c = slide.shapes.add_textbox(left + Inches(0.25), top + Inches(0.25), col_w - Inches(0.5), Inches(4.4))
                    tf_c = tb_c.text_frame
                    tf_c.word_wrap = True

                    p_ct = tf_c.paragraphs[0]
                    p_ct.text = c_title
                    p_ct.font.size = Pt(18)
                    p_ct.font.bold = True
                    p_ct.font.color.rgb = C_ICE
                    p_ct.space_after = Pt(14)

                    for line in c_text.split('\n'):
                        p_b = tf_c.add_paragraph()
                        p_b.text = line
                        p_b.font.size = Pt(14)
                        p_b.font.color.rgb = C_TEXT_HI
                        p_b.space_after = Pt(8)

            elif data["type"] == "vis_left":
                # Left side: Visual Placeholder Box (for screenshots / diagram images)
                left_box = slide.shapes.add_shape(1, Inches(0.8), Inches(1.8), Inches(5.4), Inches(4.9))
                left_box.fill.solid()
                left_box.fill.fore_color.rgb = C_SURFACE
                left_box.line.color.rgb = C_SKY_BLUE

                tb_v = slide.shapes.add_textbox(Inches(1.0), Inches(2.2), Inches(5.0), Inches(4.1))
                tf_v = tb_v.text_frame
                tf_v.word_wrap = True

                p_vt = tf_v.paragraphs[0]
                p_vt.text = data["vis_box_title"]
                p_vt.font.size = Pt(18)
                p_vt.font.bold = True
                p_vt.font.color.rgb = C_AMBER
                p_vt.alignment = PP_ALIGN.CENTER
                p_vt.space_after = Pt(14)

                p_vd = tf_v.add_paragraph()
                p_vd.text = data["vis_box_desc"]
                p_vd.font.size = Pt(14)
                p_vd.font.color.rgb = C_TEXT_MID
                p_vd.alignment = PP_ALIGN.CENTER

                # Right side: Explanatory Bullets Card
                right_box = slide.shapes.add_shape(1, Inches(6.5), Inches(1.8), Inches(6.0), Inches(4.9))
                right_box.fill.solid()
                right_box.fill.fore_color.rgb = C_SURFACE
                right_box.line.color.rgb = C_SURFACE_LIGHT

                tb_r = slide.shapes.add_textbox(Inches(6.75), Inches(2.0), Inches(5.5), Inches(4.5))
                tf_r = tb_r.text_frame
                tf_r.word_wrap = True

                p_rt = tf_r.paragraphs[0]
                p_rt.text = "💡 Жүйенің жұмыс істеу механизмі"
                p_rt.font.size = Pt(18)
                p_rt.font.bold = True
                p_rt.font.color.rgb = C_ICE
                p_rt.space_after = Pt(12)

                for bullet in data["bullets"]:
                    p_b = tf_r.add_paragraph()
                    p_b.text = bullet
                    p_b.font.size = Pt(14)
                    p_b.font.color.rgb = C_TEXT_HI
                    p_b.space_after = Pt(10)

    try:
        prs.save(filename)
        print(f"✓ Defense Presentation successfully created: {filename}")
    except PermissionError:
        alt_filename = filename.replace(".pptx", "_v2.pptx")
        prs.save(alt_filename)
        print(f"✓ Defense Presentation saved as alternative (original file open): {alt_filename}")

if __name__ == "__main__":
    out_dir = r"C:\Users\boss4\Downloads\Smart-CarShare-main"
    pptx_file = os.path.join(out_dir, "Smart_CarShare_Defense_KZ.pptx")
    create_kz_defense_presentation(pptx_file)
