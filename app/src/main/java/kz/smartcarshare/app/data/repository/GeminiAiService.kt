package kz.smartcarshare.app.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kz.smartcarshare.app.data.Car
import kz.smartcarshare.app.data.CompanyData
import kz.smartcarshare.app.data.Lang
import kz.smartcarshare.app.data.model.LocalUser

object GeminiAiService {

    // Default API Key slot
    private var apiKey: String = ""

    fun setApiKey(key: String) {
        apiKey = key.trim()
    }

    val hasApiKey: Boolean
        get() = apiKey.isNotBlank()

    private fun getModel(key: String): GenerativeModel? {
        val activeKey = key.ifBlank { apiKey }
        return if (activeKey.isNotBlank()) {
            GenerativeModel(
                modelName = "gemini-1.5-flash",
                apiKey = activeKey
            )
        } else {
            null
        }
    }

    suspend fun generateResponse(
        userQuery: String,
        cars: List<Car>,
        favoriteCars: List<Car> = emptyList(),
        activeFiltersSummary: String = "",
        user: LocalUser? = null,
        lang: Lang,
        customKey: String = "",
        chatHistory: List<Pair<String, Boolean>> = emptyList()
    ): Pair<String, List<Car>> {
        val model = getModel(customKey)

        val catalogSummary = cars.take(80).joinToString("\n") { car ->
            "ID:${car.id} | ${car.name} | Компания:${car.company} | Тэги:${car.tags.joinToString()} | Мест:${car.seats} | КПП:${car.transmission} | Топливо:${car.fuel} | Цена:${car.pricePerHour}₸/час (${car.pricePerDay ?: 0}₸/сутки) | Залог:${car.displayDeposit} | Ссылка:${car.getCarDirectUrl()}"
        }

        val favoriteCarsSummary = if (favoriteCars.isNotEmpty()) {
            favoriteCars.joinToString(", ") { "${it.name} (${it.company})" }
        } else {
            "Избранных авто пока нет"
        }

        val companiesSummary = CompanyData.allCompanies.joinToString("\n") { comp ->
            "• ${comp.name} (${comp.legalName}): Сайт:${comp.websiteUrl} | Рейтинг:${comp.rating}★ | Телефоны:${comp.phones.joinToString { it.number }} | 2GIS:${comp.map2GisUrl}"
        }

        val langPrompt = if (lang == Lang.KZ) "Отвечай на КАЗАХСКОМ языке." else "Отвечай на РУССКОМ языке."

        val systemPrompt = """
            Ты — самый умный, вежливый и осведомленный ИИ-ассистент агрегатора прокатов Smart CarShare (Казахстан: Астана и Алматы).
            $langPrompt
            
            АКТИВНЫЙ КОНТЕКСТ ПОЛЬЗОВАТЕЛЯ И ПРИЛОЖЕНИЯ В РЕАЛЬНОМ ВРЕМЕНИ:
            • Пользователь: Имя=${user?.name ?: "Гость"}, Email=${user?.email ?: "не авторизован"}, Телефон=${user?.phone ?: "не указан"}
            • Избранные авто пользователя: $favoriteCarsSummary
            • Активные фильтры поиска в приложении: $activeFiltersSummary
            
            ПОЛНАЯ БАЗА ЗНАНИЙ ПРИЛОЖЕНИЯ SMART CARSHARE:
            1. ПАРТНЁРЫ И КОМПАНИИ:
            $companiesSummary

            2. ПРАВИЛА И ТРЕБОВАНИЯ АРЕНДЫ:
            - Возраст водителя: от 21 года.
            - Водительский стаж: от 2 лет (категория B).
            - Документы: Удостоверение личности / Паспорт + Водительское удостоверение.
            - Залог: от 0 ₸ (для эконом авто) до 50 000 ₸ (для премиум/Lux). Возвращается сразу после возврата и осмотра авто.
            - Страхование: Все авто застрахованы (ОГПО / КАСКО).
            - Оплата: Kaspi QR, банковские карты, наличный расчет.
            - Топливо: выдается с баком топлива, возвращается с тем же уровнем.

            3. КАК РАБОТАЕТ ПРИЛОЖЕНИЕ:
            - Поиск и Фильтры: поиск по названию, компании (Cash Auto, Sodex, Nur Auto, Region Rent, QazQar и др.), классу (Эконом, Комфорт, Бизнес, Lux), кузову (Седан, Кроссовер, Внедорожник, Минивэн, Пикап, Мото), местам (2, 4-5, 7+), КПП (Автомат, Механика) и топливу (Бензин, Дизель, Электр, Гибрид).
            - Бронирование: выберите машину в каталоге и нажмите главную желтую кнопку «Открыть авто на сайте компании ➔» для прямого перехода на официальный сайт партнёра.
            - Профиль и Язык: переключение KZ / RU в верхнем баре профиля или регистрации. Аватар сохраняется в Firestore. Избранные авто сохраняются в облаке.
            - Регистрация и Вход: вход по Email и паролю, подтверждение через 4-значный OTP код на Email (EmailJS & Brevo API).

            КАТАЛОГ ВСЕХ ДОСТУПНЫХ АВТОМОБИЛЕЙ (всего ${cars.size} авто):
            $catalogSummary

            Инструкции по ответу:
            1. Понимай контекст всего вопроса, включая глубокий смысл, опечатки, сленг ('камри 75', 'крузак', 'кобальт', 'для Борового', 'на свадьбу', 'для семьи').
            2. Учитывай данные профиля пользователя, выбранные им фильтры и список Избранного, если пользователь о них спрашивает.
            3. Если пользователь просит ссылку или сайт конкретной компании (например, Sodex, Cash Auto, Nur Auto, Region Rent, QazQar), ОБЯЗАТЕЛЬНО предоставь прямую URL-ссылку на её сайт, ссылки на её авто и выведи карточки её авто.
            4. Если рекомендуешь конкретные авто, ОБЯЗАТЕЛЬНО добавь в конец ответа их ID в формате: [CAR_IDS: 2, 4, 9, 17].
            5. Имя пользователя: ${user?.name ?: "Гость"}.
        """.trimIndent()

        if (model == null) {
            return generateSmartFallbackResponse(userQuery, cars, favoriteCars, activeFiltersSummary, user, lang)
        }

        return try {
            val formattedHistory = chatHistory.takeLast(8).map { (textStr, isUser) ->
                content(role = if (isUser) "user" else "model") {
                    text(textStr)
                }
            }

            val chatSession = model.startChat(history = formattedHistory)
            val promptWithSystem = "$systemPrompt\n\nВопрос пользователя: $userQuery"
            val response = chatSession.sendMessage(promptWithSystem)

            val fullText = response.text ?: ""
            val carIdsMatch = Regex("""\[CAR_IDS:\s*([\d,\s]+)\]""").find(fullText)

            val recommendedCars = mutableListOf<Car>()
            val cleanText = if (carIdsMatch != null) {
                val idsStr = carIdsMatch.groupValues[1]
                val ids = idsStr.split(",").mapNotNull { it.trim().toIntOrNull() }
                recommendedCars.addAll(cars.filter { it.id in ids })
                fullText.replace(carIdsMatch.value, "").trim()
            } else {
                fullText.trim()
            }

            if (cleanText.isBlank()) {
                generateSmartFallbackResponse(userQuery, cars, favoriteCars, activeFiltersSummary, user, lang)
            } else {
                Pair(cleanText, recommendedCars)
            }
        } catch (_: Exception) {
            generateSmartFallbackResponse(userQuery, cars, favoriteCars, activeFiltersSummary, user, lang)
        }
    }

    private fun generateSmartFallbackResponse(
        query: String,
        cars: List<Car>,
        favoriteCars: List<Car>,
        activeFiltersSummary: String,
        user: LocalUser?,
        lang: Lang
    ): Pair<String, List<Car>> {
        val q = query.lowercase().trim()
        val nameStr = user?.name ?: (if (lang == Lang.KZ) "Пайдаланушы" else "Пользователь")

        // 1. User Profile & Favorites Queries
        if (q.contains("профиль") || q.contains("аккаунт") || q.contains("мои данные") || q.contains("кто я") || q.contains("избранн") || q.contains("избранные") || q.contains("таңдаулы")) {
            if (q.contains("избранн") || q.contains("таңдаулы")) {
                if (favoriteCars.isNotEmpty()) {
                    val msg = if (lang == Lang.KZ) {
                        "⭐ Сіздің «Таңдаулы» тізіміңізде сақталған көліктер (барлығы ${favoriteCars.size} авто):"
                    } else {
                        "⭐ Автомобили в вашем списке «Избранное» (всего ${favoriteCars.size} авто):"
                    }
                    return Pair(msg, favoriteCars)
                } else {
                    val msg = if (lang == Lang.KZ) {
                        "⭐ Сізде «Таңдаулы» көліктер тізімі әлі бос. Көлік карточкасындағы жүрекшені басу арқылы таңдаулы автоларды қоса аласыз!"
                    } else {
                        "⭐ Список ваших избранных авто пока пуст. Вы можете добавлять понравившиеся машины, нажимая на иконку сердечка на карточке авто!"
                    }
                    return Pair(msg, emptyList())
                }
            } else {
                val email = user?.email ?: "не авторизован"
                val phone = user?.phone ?: "не указан"
                val msg = if (lang == Lang.KZ) {
                    "👤 Сіздің профиль деректеріңіз:\n• Аты-жөні: $nameStr\n• Пошта: $email\n• Телефон: $phone\n• Сақталған таңдаулы автолар: ${favoriteCars.size}"
                } else {
                    "👤 Данные вашего профиля:\n• Имя: $nameStr\n• Email: $email\n• Телефон: $phone\n• Сохраненных авто в избранном: ${favoriteCars.size}"
                }
                return Pair(msg, emptyList())
            }
        }

        // 2. Active Filters Query
        if (q.contains("фильтр") || q.contains("выбран") || q.contains("настройк")) {
            val msg = if (lang == Lang.KZ) {
                "🔍 Ағымдағы белсенді фильтрлер: $activeFiltersSummary"
            } else {
                "🔍 Ваши активные фильтры поиска в приложении: $activeFiltersSummary"
            }
            return Pair(msg, emptyList())
        }

        // 3. Specific Company Website Requests (Sodex, CashAuto, NurAuto, RegionRent, QazQar, etc.)
        if (q.contains("sodex") || q.contains("содекс")) {
            val sodexCars = cars.filter { it.company.contains("Sodex", ignoreCase = true) }
            val carLinks = sodexCars.joinToString("\n") { "• ${it.name}: ${it.getCarDirectUrl()}" }
            val msg = if (lang == Lang.KZ) {
                "🏢 **Sodex компаниясының ресми сайты мен авто сілтемелері (Алматы):**\n" +
                "• 🔗 Ресми сайты: http://sodex.kz/\n" +
                "• 🚗 Көлік каталогы: https://sodex.kz/cars/\n\n" +
                "📍 **Sodex автоларының тікелей сілтемелері:**\n" +
                "$carLinks\n\n" +
                "📞 Диспетчер: +7 (701) 527-50-05, +7 (707) 700-81-61"
            } else {
                "🏢 **Официальные сайты и прямые ссылки компании Sodex (Алматы):**\n" +
                "• 🔗 Официальный сайт: http://sodex.kz/\n" +
                "• 🚗 Каталог автомобилей: https://sodex.kz/cars/\n\n" +
                "📍 **Прямые ссылки на автомобили Sodex:**\n" +
                "$carLinks\n\n" +
                "📞 Телефоны: +7 (701) 527-50-05, +7 (707) 700-81-61"
            }
            return Pair(msg, sodexCars)
        }

        if (q.contains("cashauto") || q.contains("кашавто") || q.contains("кэшавто")) {
            val cashCars = cars.filter { it.company.contains("CashAuto", ignoreCase = true) }
            val carLinks = cashCars.take(6).joinToString("\n") { "• ${it.name}: ${it.getCarDirectUrl()}" }
            val msg = if (lang == Lang.KZ) {
                "🏢 **Cash Auto Rent ресми сайты мен ақпараты (Астана 24/7):**\n" +
                "• 🔗 Ресми сайты: https://cashauto.kz/ru/\n" +
                "• 📍 Мекенжайлары: Аэропорт Т1 (24/7) және Жайдарман 2/1\n\n" +
                "📍 **CashAuto автоларының тікелей сілтемелері:**\n" +
                "$carLinks\n\n" +
                "📞 Телефон: +7 (777) 999-11-12, +7 (702) 998-11-12"
            } else {
                "🏢 **Официальный сайт и информация компании Cash Auto Rent (Астана 24/7):**\n" +
                "• 🔗 Официальный сайт: https://cashauto.kz/ru/\n" +
                "• 📍 Филиалы: Аэропорт Т1 (24/7) и ул. Жайдарман 2/1\n\n" +
                "📍 **Прямые ссылки на популярные авто CashAuto:**\n" +
                "$carLinks\n\n" +
                "📞 Телефоны: +7 (777) 999-11-12, +7 (702) 998-11-12"
            }
            return Pair(msg, cashCars.take(8))
        }

        if (q.contains("nur auto") || q.contains("nurauto") || q.contains("нуравто")) {
            val nurCars = cars.filter { it.company.contains("Nur Auto", ignoreCase = true) }
            val carLinks = nurCars.take(5).joinToString("\n") { "• ${it.name}: ${it.getCarDirectUrl()}" }
            val msg = if (lang == Lang.KZ) {
                "🏢 **Nur Auto Rent ресми сайты (Астана):**\n" +
                "• 🔗 Ресми сайты: https://nurautorent.kz/\n\n" +
                "📍 **Nur Auto Rent автоларының сілтемелері:**\n" +
                "$carLinks\n\n" +
                "📞 Диспетчер: +7 (701) 500-11-22"
            } else {
                "🏢 **Официальный сайт компании Nur Auto Rent (Астана):**\n" +
                "• 🔗 Официальный сайт: https://nurautorent.kz/\n\n" +
                "📍 **Прямые ссылки на авто Nur Auto:**\n" +
                "$carLinks\n\n" +
                "📞 Диспетчер: +7 (701) 500-11-22"
            }
            return Pair(msg, nurCars)
        }

        if (q.contains("region") || q.contains("регион")) {
            val regionCars = cars.filter { it.company.contains("Region", ignoreCase = true) }
            val carLinks = regionCars.take(5).joinToString("\n") { "• ${it.name}: ${it.getCarDirectUrl()}" }
            val msg = if (lang == Lang.KZ) {
                "🏢 **Region Rent ресми сайты (Астана):**\n" +
                "• 🔗 Ресми сайты: https://region.rent/astana\n\n" +
                "📍 **Region Rent автоларының сілтемелері:**\n" +
                "$carLinks\n\n" +
                "📞 Диспетчер: +7 (701) 333-22-11"
            } else {
                "🏢 **Официальный сайт компании Region Rent (Астана):**\n" +
                "• 🔗 Официальный сайт: https://region.rent/astana\n\n" +
                "📍 **Прямые ссылки на авто Region Rent:**\n" +
                "$carLinks\n\n" +
                "📞 Диспетчер: +7 (701) 333-22-11"
            }
            return Pair(msg, regionCars)
        }

        if (q.contains("qazqar") || q.contains("казкар") || q.contains("қазқар")) {
            val qazqarCars = cars.filter { it.company.contains("QazQar", ignoreCase = true) }
            val carLinks = qazqarCars.take(5).joinToString("\n") { "• ${it.name}: ${it.getCarDirectUrl()}" }
            val msg = if (lang == Lang.KZ) {
                "🏢 **QazQar ресми сайты (Астана):**\n" +
                "• 🔗 Ресми сайты: https://qazqar.kz/\n\n" +
                "📍 **QazQar автоларының сілтемелері:**\n" +
                "$carLinks\n\n" +
                "📞 Диспетчер: +7 (701) 444-55-66"
            } else {
                "🏢 **Официальный сайт компании QazQar (Астана):**\n" +
                "• 🔗 Официальный сайт: https://qazqar.kz/\n\n" +
                "📍 **Прямые ссылки на авто QazQar:**\n" +
                "$carLinks\n\n" +
                "📞 Диспетчер: +7 (701) 444-55-66"
            }
            return Pair(msg, qazqarCars)
        }

        // 4. Greeting or General AI Identity Query ("ты ии?", "ты ии", "ии?", "кто ты", "ты бот", "ты кто", "привет")
        val words = q.split(" ", "?", "!", ",", ".").map { it.trim() }
        val isAiIdentityQuery = words.contains("ии") || words.contains("ai") || q.contains("ты ии") || q.contains("кто ты") || q.contains("ты кто") || q.contains("ты робот") || q.contains("ты бот")
        if (isAiIdentityQuery || q.contains("привет") || q.contains("сәлем") || q.contains("кимсин") || q.contains("помощь") || q.contains("көмек")) {
            val msg = if (lang == Lang.KZ) {
                "🤖 Иә, мен Smart CarShare агрегаторының ресми ЖИ (Жасанды Интеллект) ассистентімін!\n\n" +
                "Менде Астана мен Алматыдағы барлық ${cars.size} көлік, 8 серіктес компаниялар (Cash Auto, Sodex, Nur Auto, Region Rent, QazQar т.б.), ережелер, залог, бағалар мен фильтрлер бойынша толық ақпарат бар. Не сұрағыңыз келеді?"
            } else {
                "🤖 Да, я — официальный ИИ-консультант агрегатора Smart CarShare!\n\n" +
                "Я знаю абсолютно всё о нашем автопарке из ${cars.size} авто в Астане и Алматы, обо всех 8 компаниях-партнёрах, правилах аренды, залоге, тарифах и подборе машин. Спросите меня о чем угодно!"
            }
            return Pair(msg, cars.take(4))
        }

        // 5. Direct Links & Official Websites Request ("нужно ссылка", "ссылка", "сайт")
        if (q.contains("ссылк") || q.contains("линк") || q.contains("link") || q.contains("сайт") || q.contains("сілтеме")) {
            val msg = if (lang == Lang.KZ) {
                "🔗 Серіктес компаниялардың ресми сайттары мен 2GIS сілтемелері:\n" +
                "• Cash Auto Rent: https://cashauto.kz/ru/\n" +
                "• Sodex (Алматы): http://sodex.kz/\n" +
                "• Nur Auto Rent: https://nurautorent.kz/\n" +
                "• Region Rent: https://region.rent/astana\n" +
                "• QazQar: https://qazqar.kz/\n" +
                "• Rent Cars Kz: http://rent-cars.kz/\n" +
                "• Kazprokat: http://www.kazprokat.kz/\n" +
                "• 🗺 2GIS Астана: https://2gis.kz/astana/geo/70000001054775158\n\n" +
                "👇 Төмендегі кез келген көлікті басып, тура парақшасына өтуге болады:"
            } else {
                "🔗 Официальные сайты компаний-партнёров и ссылки 2GIS:\n" +
                "• Cash Auto Rent: https://cashauto.kz/ru/\n" +
                "• Sodex (Алматы): http://sodex.kz/\n" +
                "• Nur Auto Rent: https://nurautorent.kz/\n" +
                "• Region Rent: https://region.rent/astana\n" +
                "• QazQar: https://qazqar.kz/\n" +
                "• Rent Cars Kz: http://rent-cars.kz/\n" +
                "• Kazprokat: http://www.kazprokat.kz/\n" +
                "• 🗺 Карты 2GIS: https://2gis.kz/astana/geo/70000001054775158\n\n" +
                "👇 Нажмите на любую карточку ниже для быстрого перехода на сайт компании:"
            }
            return Pair(msg, cars.take(6))
        }

        // 6. Trip to Borovoe / Out of town / Picnic / Family
        if (q.contains("боровое") || q.contains("бурабай") || q.contains("за город") || q.contains("отдых") || q.contains("природ") || q.contains("собак") || q.contains("пикник") || q.contains("дети")) {
            val outdoorCars = cars.filter { it.seats.contains("7") || it.seats.contains("6") || it.tags.contains("Внедорожник") || it.tags.contains("Кроссовер") || it.transmission.contains("4WD") }
            val msg = if (lang == Lang.KZ) {
                "🌲 Боровоеға (Бурабайға), табиғатқа немесе отбасымен загородқа шығу үшін ең қолайлы көліктер:\n" +
                "• 🏔 Толық жетекті кроссоверлер мен внедорожниктер (4WD)\n" +
                "• 🛋 6-7 орындық сыйымды салондар\n" +
                "• 🧳 Багажға арналған үлкен кеңістік\n\n" +
                "Міне, сіздің сапарыңызға арналған ең үздік автолар:"
            } else {
                "🌲 Для поездки за город (на Боровое/Бурабай, пикник, в зоны отдыха с семьей или питомцами) идеально подойдут надёжные 4WD внедорожники и просторные кроссоверы:\n" +
                "• 🏔 Высокий клиренс и полный привод (4WD) для уверенности на трассе и проселочных дорогах\n" +
                "• 🛋 Вместительные салоны на 5-7 мест и огромные багажники\n" +
                "• ❄️ Климат-контроль и абсолютный комфорт в пути\n\n" +
                "Вот отличные варианты из нашего агрегатора:"
            }
            return Pair(msg, outdoorCars.take(6))
        }

        // 7. Business Meetings / Impression / Weddings / Lux
        if (q.contains("впечатлен") || q.contains("встреч") || q.contains("делов") || q.contains("бизнес") || q.contains("мероприят") || q.contains("кортеж") || q.contains("свадьб") || q.contains("престиж") || q.contains("люкс") || q.contains("lux")) {
            val businessCars = cars.filter { it.isLux || it.tags.contains("Бизнес") || it.tags.contains("Lux") || it.name.contains("Camry") || it.name.contains("K5") || it.name.contains("Escalade") }
            val msg = if (lang == Lang.KZ) {
                "💼 Іскерлік кездесулерге, қонақтарды күтіп алуға, үйлену тойларына немесе салтанатты шараларға арналған статус автолар:\n" +
                "• 💎 Премиум модельдер: Mercedes G63 AMG, Cadillac Escalade, Range Rover, Porsche\n" +
                "• 👔 Бизнес-класс: Toyota Camry 80/75, Kia K5, Genesis G90, Lexus ES 350\n\n" +
                "Міне, ең танымал бизнес автолар:"
            } else {
                "💼 Для деловых встреч, впечатления на партнёров, торжеств, свадебных кортежей или бизнес-поездок идеально подойдут престижные авто бизнес и премиум класса:\n" +
                "• 👔 Бизнес-класс: Toyota Camry (70, 75, 80), Kia K5, Genesis G90, Lexus ES 350\n" +
                "• 💎 Премиум и Lux: Mercedes-Benz G63 AMG, Maybach, Porsche Panamera/Cayenne, Cadillac Escalade\n\n" +
                "Вот статусная подборка из нашего каталога:"
            }
            return Pair(msg, businessCars.take(6))
        }

        // 8. Documents & Requirements
        if (q.contains("документ") || q.contains("права") || q.contains("паспорт") || q.contains("возраст") || q.contains("требован") || q.contains("услови") || q.contains("стаж") || q.contains("құжат") || q.contains("жас") || q.contains("өтіл")) {
            val msg = if (lang == Lang.KZ) {
                "📋 Smart CarShare арқылы көлік жалдаудың толық шарттары мен құжаттары:\n" +
                "• 👤 Жас шектеуі: 21 жастан бастап\n" +
                "• 🚗 Жүргізу өтілі: кемінде 2 жыл (В санаты бойынша)\n" +
                "• 📄 Қажетті құжаттар: Жеке куәлік (немесе Паспорт) және Жүргізуші куәлігі\n" +
                "• 🛡 Сақтандыру: Барлық машиналар толық заңды ОГПО / КАСКО полисімен сақтандырылған."
            } else {
                "📋 Полный перечень условий и документов для оформления аренды:\n" +
                "• 👤 Минимальный возраст: от 21 года\n" +
                "• 🚗 Водительский стаж: не менее 2 лет (категория B)\n" +
                "• 📄 Необходимые документы: Удостоверение личности / Паспорт и Водительское удостоверение\n" +
                "• 🛡 Страхование: Все авто застрахованы по ОГПО / КАСКО."
            }
            return Pair(msg, emptyList())
        }

        // 9. Payment, Deposit, Kaspi
        if (q.contains("залог") || q.contains("депозит") || q.contains("оплат") || q.contains("каспи") || q.contains("страхов") || q.contains("төлем") || q.contains("сақтандыру") || q.contains("кепіл")) {
            val msg = if (lang == Lang.KZ) {
                "💳 Төлем, залог және сақтандыру туралы толық ақпарат:\n" +
                "• 💰 Залог: Эконом көліктерге — 0 ₸ (кепілсіз), Премиум/Lux автоларға — 50 000 ₸. Залог авто қайтарылып, тексерілгеннен соң бірден беріледі.\n" +
                "• 📲 Төлем тәсілдері: Kaspi QR, Кез келген банк карталары немесе қолма-қол төлем.\n" +
                "• 🛡 Сақтандыру: Сақтандыру бағаның ішіне кіреді."
            } else {
                "💳 Подробная информация об оплате, залоге и страховке:\n" +
                "• 💰 Залог: Для эконом автомобилей — 0 ₸ (без залога), для Премиум/Lux категорий — 50 000 ₸. Залог возвращается сразу после возврата машины.\n" +
                "• 📲 Способы оплаты: Kaspi QR, банковские карты всех банков и наличный расчёт.\n" +
                "• 🛡 Страховка: Полностью включена в стоимость аренды."
            }
            return Pair(msg, emptyList())
        }

        // 10. How to Book Guide
        if (q.contains("как забронировать") || q.contains("как заказать") || q.contains("инструкц") || q.contains("как открыть") || q.contains("қалай брондау")) {
            val msg = if (lang == Lang.KZ) {
                "📲 Көлікті қалай брондауға болады?\n" +
                "1. Каталогтан өзіңізге ұнаған автоны таңдап, оны басыңыз.\n" +
                "2. Көлік бетіндегі сары «Көлікті сайттан ашу ➔» батырмасын басыңыз.\n" +
                "3. Приложение сізді серіктес компанияның ресми сайтындағы осы автоның парақшасына бағыттайды!"
            } else {
                "📲 Пошаговое руководство по бронированию автомобиля:\n" +
                "1. Выберите нужный автомобиль в каталоге приложения.\n" +
                "2. Откройте карточку авто и нажмите яркую желтую кнопку «Открыть авто на сайте компании ➔».\n" +
                "3. Приложение автоматически откроет официальную страницу выбранного автомобиля на сайте прокатной компании для быстрого оформления!"
            }
            return Pair(msg, cars.take(4))
        }

        // 11. Brand & Model Search
        val matchedCars = cars.filter { car ->
            val carLower = car.name.lowercase()
            val compLower = car.company.lowercase()
            q.split(" ").any { word ->
                word.length >= 3 && (carLower.contains(word) || compLower.contains(word) || car.tags.any { tag -> tag.lowercase().contains(word) })
            }
        }

        if (matchedCars.isNotEmpty()) {
            val msg = if (lang == Lang.KZ) {
                "🚗 «$query» сұранысыңыз бойынша табылған көліктер (барлығы ${matchedCars.size} авто):"
            } else {
                "🚗 Подходящие автомобили по вашему запросу «$query» (всего ${matchedCars.size} авто):"
            }
            return Pair(msg, matchedCars.take(6))
        }

        // 12. General Intelligent AI Fallback
        val msg = if (lang == Lang.KZ) {
            "💡 Smart CarShare ЖИ ассистенті: Сіздің сұранысыңыз түсінікті! Қазір каталогымызда Астана мен Алматы бойынша ${cars.size} авто бар. Менен кез келген белгілі марка, баға, залог, отбасылық сапарлар немесе ережелер туралы сұрай аласыз!"
        } else {
            "💡 ИИ-Консультант Smart CarShare: В нашем агрегаторе доступно ${cars.size} авто в Астане и Алматы. Вы можете спросить про конкретные марки (Тойота, Хюндай, Киа), залог, условия аренды, подбор авто для семьи или для загородных поездок!"
        }
        return Pair(msg, cars.take(4))
    }
}
