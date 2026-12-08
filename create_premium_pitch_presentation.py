import os
import pptx
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.enum.text import PP_ALIGN
from pptx.dml.color import RGBColor

def create_pitch_presentation(filename):
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)

    blank_layout = prs.slide_layouts[6]

    # Color Palette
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
            "tagline": "Қазақстандағы ең ақылды автопрокат пен каршеринг агрегаторы",
            "meta": "⚡ 8 Серіктес Компания · 153 Көлік · Астана & Алматы · Gemini ЖИ 24/7"
        },
        # Slide 2: Problem & Solution
        {
            "type": "cards_2",
            "title": "🔥 Проблема vs Бұзып жарған Шешім",
            "subtitle": "Клиенттердің бас ауруын қалай нөлге түсірдік?",
            "card1_title": "❌ Бұрын қалай еді? (Бас ауруы)",
            "card1_body": [
                "• 10 түрлі прокаттың сайтын жеке-жеке қарап шаршау.",
                "• Хабарлассаң — бағасы басқа немесе авто бос емес.",
                "• Қай қайсысында қандай залог, шарт екені белгісіз.",
                "• Прокат таңдауға 2-3 сағат уақыт кететін."
            ],
            "card2_title": "🚀 Smart CarShare шешімі! (Лезде)",
            "card2_body": [
                "• Барлық 8 ірі прокат (CashAuto, Sodex, QazQar т.б.) БІР жерде!",
                "• Нақты 153 авто, шынайы бағалар мен фотолар.",
                "• Басты сары батырмамен — ресми сайтқа БІР кликпен өту!",
                "• Барлығы 30 секунд ішінде дайын!"
            ]
        },
        # Slide 3: Live Fleet & Partnerships
        {
            "type": "metrics_3",
            "title": "🚘 Ортақ Автопарк және Серіктестер",
            "subtitle": "Қазақстандағы ең сенімді прокат брендтері",
            "metric1": "153", "m1_label": "Белсенді көліктер каталогы",
            "metric2": "8", "m2_label": "Ресми серіктес компания",
            "metric3": "24/7", "m3_label": "Аэропорт Т1 & Доставка",
            "body": "Cash Auto Rent (Аэропорт 24/7), Sodex (Алматы), Nur Auto, Region Rent, QazQar, Rent Cars Kz, Kazprokat, Silk Way — барлығы біріктірілген."
        },
        # Slide 4: Tech Stack
        {
            "type": "cards_3",
            "title": "⚡ Заманауи Технологиялық Стек",
            "subtitle": "Мобильді әзірлеудегі ең соңғы стандарттар",
            "c1_title": "📱 Android UI & State",
            "c1_text": "• Kotlin 2.0+ & Jetpack Compose\n• MVVM & StateFlow\n• Material Design 3\n• Декларативті жылдам UI",
            "c2_title": "☁️ Cloud Realtime DB",
            "c2_text": "• Firebase Firestore\n• addSnapshotListener\n• Сайтта авто өзгерсе — қосымшада ЛЕЗДЕ жаңарады",
            "c3_title": "🔐 Қауіпсіздік & Email",
            "c3_text": "• Firebase Auth\n• 4 таңбалы Email OTP код (EmailJS & Brevo API)\n• Base64 Аватар сақтау"
        },
        # Slide 5: Powerful Filters
        {
            "type": "cards_2",
            "title": "🎯 8 Параметрлік Экстремалды Фильтр",
            "subtitle": "Кез келген автоны 3 секундта табу жүйесі",
            "card1_title": "🔍 Подбор параметрлері",
            "card1_body": [
                "• Компания: CashAuto, Sodex, NurAuto, QazQar т.б.",
                "• Маркасы & Модель: Тойота, Хюндай, Киа, Кобальт т.б.",
                "• Класы: Эконом, Комфорт, Бизнес, Lux",
                "• Шасси түрі (12 түр): Седан, Кроссовер, Внедорожник, Купе..."
            ],
            "card2_title": "⚙️ Сипаттамалар & Сұрыптау",
            "card2_body": [
                "• Орындар саны: 2 орын, 4-5 орын, 6-7 орын",
                "• Коробка (КПП): Автомат, Механика, Редуктор",
                "• Отын түрі: Бензин, Дизель, Электр, Гибрид",
                "• Сұрыптау: Арзаннан / Қымбаттан"
            ]
        },
        # Slide 6: Generative Gemini AI Assistant
        {
            "type": "ai_slide",
            "title": "🧠 Генеративті ЖИ-Консультант Gemini 1.5 Flash",
            "subtitle": "Адам сияқты сөйлесетін, сленгтерді түсінетін ақылды көмекші",
            "bullets": [
                "🗣 Адамша түсінеді: Сленг, қате жазылған сөздерді шешеді («крузак», «камри 75», «кобальт», «Боровоеға», «тойға»).",
                "🌲 Өмірлік ситуациялар: «Отбасымен Боровоеға загородқа шығуға», «Деловой кездесуге», «Үйлену тойына» тура авто ұсынады.",
                "🧠 360° Контекст Жады: Сөйлесу тарихын сақтайды, пайдаланушының таңдаулы автолары мен профилін біледі.",
                "📱 Интерактивті карточкалар: Жауаппен бірге автоның карточкасын чатқа ЛЕЗДЕ шығарады."
            ]
        },
        # Slide 7: Automation & Stealth Scraper
        {
            "type": "cards_2",
            "title": "🤖 Python Stealth Scraper & Автосинхронизация",
            "subtitle": "Каталогтың 100% өзектілігін фонода ұстау",
            "card1_title": "🕷 Ақылды Скрапинг",
            "card1_body": [
                "• stealth_scraper.py прокат сайттарын сканерлейді.",
                "• Модельді, бағаны, ресми фотоны және directUrl сілтемесін жинайды.",
                "• Сайтта машина сатылса не жоғалса — автоматты өшіреді."
            ],
            "card2_title": "🔄 Лезде Синхрондау",
            "card2_body": [
                "• Деректер REST API арқылы Firestore-ға жазылады.",
                "• Приложение addSnapshotListener арқылы өзгерісті ұстап алады.",
                "• Барлық юзерде каталог қайта жүктеусіз ЛЕЗДЕ жаңарады."
            ]
        },
        # Slide 8: Conclusion & Pitch
        {
            "type": "cover",
            "title": "Smart CarShare — Дайын Продукт!",
            "tagline": "Стабильді билд · 0 қателік · GitHub репозиторийіне толық жүктелген",
            "meta": "🚀 Даму перспективасы: Kaspi Pay онлайн төлемі және Шымкент, Қарағанды қалаларына кеңею"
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
            # Decorative Top Glow Bar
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

        elif data["type"] in ["cards_2", "cards_3", "ai_slide", "metrics_3"]:
            # Header
            tb_hdr = slide.shapes.add_textbox(Inches(0.8), Inches(0.5), Inches(11.733), Inches(1.2))
            tf_hdr = tb_hdr.text_frame
            tf_hdr.word_wrap = True

            p_t = tf_hdr.paragraphs[0]
            p_t.text = data["title"]
            p_t.font.size = Pt(28)
            p_t.font.bold = True
            p_t.font.color.rgb = C_AMBER

            p_sub = tf_hdr.add_paragraph()
            p_sub.text = data["subtitle"]
            p_sub.font.size = Pt(15)
            p_sub.font.color.rgb = C_TEXT_MID

            if data["type"] == "cards_2":
                # 2 Side-by-Side Cards
                col_width = Inches(5.6)
                for idx, (c_title, c_body) in enumerate([(data["card1_title"], data["card1_body"]), (data["card2_title"], data["card2_body"])]):
                    left = Inches(0.8 + idx * 6.0)
                    top = Inches(1.9)

                    # Card Shape
                    card = slide.shapes.add_shape(1, left, top, col_width, Inches(4.8))
                    card.fill.solid()
                    card.fill.fore_color.rgb = C_SURFACE
                    card.line.color.rgb = C_SKY_BLUE if idx == 1 else C_SURFACE_LIGHT

                    tb_c = slide.shapes.add_textbox(left + Inches(0.3), top + Inches(0.3), col_width - Inches(0.6), Inches(4.2))
                    tf_c = tb_c.text_frame
                    tf_c.word_wrap = True

                    p_ct = tf_c.paragraphs[0]
                    p_ct.text = c_title
                    p_ct.font.size = Pt(20)
                    p_ct.font.bold = True
                    p_ct.font.color.rgb = C_ICE if idx == 1 else C_TEXT_HI
                    p_ct.space_after = Pt(16)

                    for bullet in c_body:
                        p_b = tf_c.add_paragraph()
                        p_b.text = bullet
                        p_b.font.size = Pt(15)
                        p_b.font.color.rgb = C_TEXT_HI
                        p_b.space_after = Pt(10)

            elif data["type"] == "cards_3":
                # 3 Columns
                col_w = Inches(3.64)
                for idx, (c_title, c_text) in enumerate([(data["c1_title"], data["c1_text"]), (data["c2_title"], data["c2_text"]), (data["c3_title"], data["c3_text"])]):
                    left = Inches(0.8 + idx * 4.0)
                    top = Inches(1.9)

                    card = slide.shapes.add_shape(1, left, top, col_w, Inches(4.8))
                    card.fill.solid()
                    card.fill.fore_color.rgb = C_SURFACE
                    card.line.color.rgb = C_SURFACE_LIGHT

                    tb_c = slide.shapes.add_textbox(left + Inches(0.25), top + Inches(0.25), col_w - Inches(0.5), Inches(4.3))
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

            elif data["type"] == "ai_slide":
                # Large Card
                card = slide.shapes.add_shape(1, Inches(0.8), Inches(1.9), Inches(11.733), Inches(4.8))
                card.fill.solid()
                card.fill.fore_color.rgb = C_SURFACE
                card.line.color.rgb = C_AMBER

                tb_c = slide.shapes.add_textbox(Inches(1.2), Inches(2.2), Inches(10.933), Inches(4.2))
                tf_c = tb_c.text_frame
                tf_c.word_wrap = True

                for idx, bullet in enumerate(data["bullets"]):
                    p_b = tf_c.add_paragraph() if idx > 0 else tf_c.paragraphs[0]
                    p_b.text = bullet
                    p_b.font.size = Pt(17)
                    p_b.font.color.rgb = C_TEXT_HI
                    p_b.space_after = Pt(16)

            elif data["type"] == "metrics_3":
                # 3 Metric Cards
                m_w = Inches(3.64)
                metrics = [
                    (data["metric1"], data["m1_label"]),
                    (data["metric2"], data["m2_label"]),
                    (data["metric3"], data["m3_label"])
                ]
                for idx, (val, lbl) in enumerate(metrics):
                    left = Inches(0.8 + idx * 4.0)
                    top = Inches(1.9)

                    card = slide.shapes.add_shape(1, left, top, m_w, Inches(2.2))
                    card.fill.solid()
                    card.fill.fore_color.rgb = C_SURFACE
                    card.line.color.rgb = C_AMBER

                    tb_m = slide.shapes.add_textbox(left + Inches(0.2), top + Inches(0.2), m_w - Inches(0.4), Inches(1.8))
                    tf_m = tb_m.text_frame
                    tf_m.word_wrap = True

                    p_v = tf_m.paragraphs[0]
                    p_v.text = val
                    p_v.font.size = Pt(44)
                    p_v.font.bold = True
                    p_v.font.color.rgb = C_AMBER
                    p_v.alignment = PP_ALIGN.CENTER

                    p_l = tf_m.add_paragraph()
                    p_l.text = lbl
                    p_l.font.size = Pt(14)
                    p_l.font.color.rgb = C_TEXT_HI
                    p_l.alignment = PP_ALIGN.CENTER

                # Lower Text Box
                card_b = slide.shapes.add_shape(1, Inches(0.8), Inches(4.4), Inches(11.733), Inches(2.3))
                card_b.fill.solid()
                card_b.fill.fore_color.rgb = C_SURFACE
                card_b.line.color.rgb = C_SKY_BLUE

                tb_b = slide.shapes.add_textbox(Inches(1.1), Inches(4.6), Inches(11.133), Inches(1.9))
                tf_b = tb_b.text_frame
                tf_b.word_wrap = True
                p_bt = tf_b.paragraphs[0]
                p_bt.text = "🏢 Серіктестік Автопарктер:"
                p_bt.font.size = Pt(18)
                p_bt.font.bold = True
                p_bt.font.color.rgb = C_ICE
                p_bt.space_after = Pt(10)

                p_bb = tf_b.add_paragraph()
                p_bb.text = data["body"]
                p_bb.font.size = Pt(16)
                p_bb.font.color.rgb = C_TEXT_HI

    prs.save(filename)
    print(f"✓ Premium Pitch Presentation successfully saved: {filename}")

if __name__ == "__main__":
    out_dir = r"C:\Users\boss4\Downloads\Smart-CarShare-main"
    pptx_file = os.path.join(out_dir, "Smart_CarShare_Pitch_Presentation_KZ.pptx")
    create_pitch_presentation(pptx_file)
