import os
import pptx
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.enum.text import PP_ALIGN
from pptx.dml.color import RGBColor

def apply_premium_design_to_presentation(filename):
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)

    blank_layout = prs.slide_layouts[6]

    # Premium Color Palette
    C_NAVY_BG = RGBColor(15, 23, 42)       # #0F172A (Deep Slate Navy Background)
    C_SURFACE = RGBColor(30, 41, 59)       # #1E293B (Card Container)
    C_SURFACE_LIGHT = RGBColor(51, 65, 85) # #334155 (Sub Card)
    C_SKY_BLUE = RGBColor(2, 132, 199)     # #0284C7 (Primary Accent)
    C_AMBER = RGBColor(245, 158, 11)       # #F59E0B (Highlight Accent Amber)
    C_ICE = RGBColor(56, 189, 248)         # #38BDF8 (Light Accent Ice)
    C_TEXT_HI = RGBColor(248, 250, 252)    # #F8FAFC (High Contrast White)
    C_TEXT_MID = RGBColor(148, 163, 184)   # #94A3B8 (Soft Text)

    slides_content = [
        # Slide 1: Cover
        {
            "type": "cover",
            "title": "Smart CarShare",
            "tagline": "Мобильный агрегатор автопроката и каршеринга в Казахстане",
            "meta": "Презентация архитектуры, технологий и ключевых функциональных возможностей"
        },
        # Slide 2: Problem & Solution
        {
            "type": "cards_2",
            "title": "Проблема и Инновационное Решение",
            "subtitle": "Как Smart CarShare объединяет и упорядочивает рынок проката",
            "card1_title": "❌ Проблема рынка",
            "card1_body": [
                "• Рынок проката разрознен, клиентам приходится искать авто на 10 разных сайтах.",
                "• Неактуальные цены, завышенные требования залога и отсутствие единой базы.",
                "• Долгий процесс бронирования и звонки операторам."
            ],
            "card2_title": "🚀 Инновационное решение Smart CarShare",
            "card2_body": [
                "• Единый агрегатор объединяет 8 компаний-партнёров и 153 автомобиля.",
                "• Настоящие фото, живые цены и прозрачные условия залога.",
                "• Главная фича: Прямой переход на официальный сайт авто по кнопке «Открыть авто на сайте компании ➔»."
            ]
        },
        # Slide 3: Architecture & Tech Stack
        {
            "type": "cards_3",
            "title": "Архитектура и Технологический Стек",
            "subtitle": "Передовые технологии разработки под Android",
            "c1_title": "📱 Android UI & Logic",
            "c1_text": "• Kotlin 2.0+ & Jetpack Compose\n• MVVM (Model-View-ViewModel)\n• StateFlow & Material Design 3\n• 100% Декларативный UI",
            "c2_title": "☁️ Облако & База Данных",
            "c2_text": "• Firebase Firestore DB\n• Realtime Snapshot Listener\n• Мгновенное обновление UI при изменении данных в облаке",
            "c3_title": "🔐 ИИ & Безопасность",
            "c3_text": "• Google Gemini 1.5 Flash SDK\n• Firebase Auth + SHA-256\n• OTP код на Email (EmailJS & Brevo API)\n• Base64 Аватар"
        },
        # Slide 4: Search & Filters
        {
            "type": "cards_2",
            "title": "Умный Поиск и Фильтрация авто",
            "subtitle": "Фильтрация каталога по 8 ключевым параметрам",
            "card1_title": "🎯 Параметры поиска",
            "card1_body": [
                "• По компании: Выбор из 8 сертифицированных партнеров (Cash Auto, Sodex, Nur Auto и др.).",
                "• По классу: Эконом, Комфорт, Комфорт+, Бизнес, Lux.",
                "• По типу кузова (12 типов): Седан, Кроссовер, Внедорожник, Минивэн, Пикап, Кабриолет..."
            ],
            "card2_title": "⚙️ Сирактеристики и Сортировка",
            "card2_body": [
                "• По КПП и Топливу: Автомат/Механика; Бензин/Дизель/Электр/Гибрид.",
                "• По количеству мест: 2 места, 4-5 мест, 6-7 мест.",
                "• Сортировка по цене: «Сначала дешевле» / «Сначала дороже»."
            ]
        },
        # Slide 5: Gemini AI
        {
            "type": "ai_slide",
            "title": "Генеративный ИИ-Консультант Gemini",
            "subtitle": "Персональный ИИ-помощник 24/7 с глубоким контекстом",
            "bullets": [
                "🧠 100% Знание Приложения: Знает все 153 авто, правила 21+/2+, залоги, контакты и филиалы 2GIS.",
                "🌲 Понимание Жизненных Ситуаций: Понимает запросы «на Боровое с семьей», «на свадьбу», «для бизнеса».",
                "🗣 Разговорный стиль: Понимает сленг, опечатки, названия марок («крузак», «камри 75», «кобальт»).",
                "📱 Интерактивность: Выводит прямые ссылки на сайты и рекомендуемые карточки авто прямо в чат."
            ]
        },
        # Slide 6: Profile & Sync
        {
            "type": "cards_2",
            "title": "Профиль Пользователя и Облачная Синхронизация",
            "subtitle": "Персонализация, Безопасность и Сохранение данных",
            "card1_title": "👤 Персональные данные",
            "card1_body": [
                "• Base64 Аватар: Фото пользователя конвертируется в Base64 JPEG Data URL и сохраняется в Firestore.",
                "• Безопасный Вход: SHA-256 хеширование паролей + OTP подтверждение Email.",
                "• Восстановление: Автоматический сброс пароля на почту."
            ],
            "card2_title": "☁️ Облачная синхронизация",
            "card2_body": [
                "• Синхронизация Языка: Переключение KZ / RU сохраняется в облачном профиле пользователя.",
                "• Избранное в Облаке: Понравившиеся авто сохраняются в Firestore и доступны при переустановке.",
                "• Автосохранение: Все настройки восстанавливаются мгновенно."
            ]
        },
        # Slide 7: Parser & Auto Sync
        {
            "type": "cards_2",
            "title": "Фоновый Парсинг и Автосинхронизация",
            "subtitle": "Автоматическое поддержание 100% актуальности каталога",
            "card1_title": "🕷 Python Stealth Scraper",
            "card1_body": [
                "• Скрипт stealth_scraper.py регулярно сканирует сайты прокатов.",
                "• Извлечение данных: Парсит название, год, официальное фото, цены и прямую ссылку directUrl.",
                "• Обновление: Если машина сдана или удалена — автоматически убирается."
            ],
            "card2_title": "🔄 Realtime UI Sync",
            "card2_body": [
                "• Firestore REST Sync: Автоматически обновляет коллекцию компаний в облачной БД.",
                "• Realtime Listener: Приложение мгновенно перерисовывает карточки авто у всех пользователей.",
                "• 0 задержек: Новые авто сразу появляются в каталоге."
            ]
        },
        # Slide 8: Conclusion
        {
            "type": "cover",
            "title": "Smart CarShare",
            "tagline": "Готовый к масштабированию продукт!",
            "meta": "Высокая готовность: Стабильный билд, 0 ошибок, выгрузка в GitHub (Kataleg/SmartCarShare)\nПерспективы: Онлайн-оплата Kaspi Pay, расширение городов (Шымкент, Караганда) и автопарков"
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

        elif data["type"] in ["cards_2", "cards_3", "ai_slide"]:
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
                col_width = Inches(5.6)
                for idx, (c_title, c_body) in enumerate([(data["card1_title"], data["card1_body"]), (data["card2_title"], data["card2_body"])]):
                    left = Inches(0.8 + idx * 6.0)
                    top = Inches(1.9)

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

    prs.save(filename)
    print(f"✓ Smart_CarShare_Presentation.pptx successfully redesigned and saved to: {filename}")

if __name__ == "__main__":
    out_dir = r"C:\Users\boss4\Downloads\Smart-CarShare-main"
    pptx_file = os.path.join(out_dir, "Smart_CarShare_Presentation.pptx")
    apply_premium_design_to_presentation(pptx_file)
