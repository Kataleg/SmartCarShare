package kz.smartcarshare.app.data

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kz.smartcarshare.app.data.local.ActiveRentalStore
import kz.smartcarshare.app.data.model.FirestoreRental
import kz.smartcarshare.app.data.repository.FirestoreCompanyRepository
import kz.smartcarshare.app.data.repository.FirestoreRentalRepository
import java.util.Locale

enum class Tariff { HOUR, DAY }
enum class SortOrder { NONE, PRICE_ASC, PRICE_DESC }

class RentalViewModel(application: Application) : AndroidViewModel(application) {

    private val rentalRepository = FirestoreRentalRepository(application)
    private val companyRepository = FirestoreCompanyRepository(application)
    private val activeRentalStore = ActiveRentalStore(application)

    private var rentalStartTimeMillis: Long = 0L
    private val _realtimeFirestoreCars = mutableStateListOf<Car>()

    init {
        startRealtimeFirestoreCarsListener()
        viewModelScope.launch {
            try {
                companyRepository.syncCompanyAndCarsToFirestore()
            } catch (_: Exception) {}
        }
        try {
            restoreActiveRental()
        } catch (_: Exception) {}
        try {
            loadFavorites("guest_user")
        } catch (_: Exception) {}
    }

    private fun startRealtimeFirestoreCarsListener() {
        try {
            val firestore = FirebaseFirestore.getInstance()
            firestore.collection("companies").addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = mutableListOf<Car>()
                    for (doc in snapshot.documents) {
                        val rawCars = doc.get("cars") as? List<Map<String, Any>> ?: continue
                        for (cMap in rawCars) {
                            try {
                                val id = (cMap["id"] as? Number)?.toInt() ?: ((cMap["id"] as? String)?.toIntOrNull() ?: 1)
                                val name = cMap["name"] as? String ?: "Auto"
                                val docCompName = doc.getString("name") ?: "Cash Auto Rent"
                                val company = if (docCompName.contains("Cash", ignoreCase = true)) {
                                    (cMap["company"] as? String)?.takeIf { it.isNotBlank() } ?: docCompName
                                } else {
                                    docCompName
                                }
                                val location = "$docCompName · Астана"
                                val imageUrl = cMap["imageUrl"] as? String ?: ""
                                val rawDirectUrl = cMap["directUrl"] as? String ?: ""
                                val pricePerHour = (cMap["pricePerHour"] as? Number)?.toInt() ?: 2500
                                val pricePerDay = (cMap["pricePerDay"] as? Number)?.toInt() ?: 20000
                                val seats = cMap["seats"] as? String ?: "5 орын"
                                val transmission = cMap["transmission"] as? String ?: "Автомат"
                                val fuel = cMap["fuel"] as? String ?: "Бензин AI-95"
                                val isLux = cMap["isLux"] as? Boolean ?: false

                                val tempCar = Car(
                                    id = id,
                                    name = name,
                                    company = company,
                                    location = location,
                                    imageUrl = imageUrl,
                                    tags = listOf(company, "Smart", "24/7"),
                                    seats = seats,
                                    transmission = transmission,
                                    fuel = fuel,
                                    pricePerHour = pricePerHour,
                                    pricePerDay = pricePerDay,
                                    isLux = isLux,
                                    directUrl = rawDirectUrl
                                )
                                val finalUrl = tempCar.getCarDirectUrl()
                                list.add(tempCar.copy(directUrl = finalUrl))
                            } catch (_: Exception) {}
                        }
                    }
                    if (list.isNotEmpty()) {
                        _realtimeFirestoreCars.clear()
                        _realtimeFirestoreCars.addAll(list)
                    }
                }
            }
        } catch (_: Exception) {}
    }

    private fun restoreActiveRental() {
        try {
            val activeState = activeRentalStore.getActiveRental()
            if (activeState.isActive && activeState.startTimeMillis > 0) {
                rentalActive = true
                rentalStartTimeMillis = activeState.startTimeMillis
                selectedCarId = activeState.carId
                tariff = if (activeState.tariffName == "DAY") Tariff.DAY else Tariff.HOUR
                activeRentalId = activeState.activeRentalId
                startLiveTicker()
            }
        } catch (_: Exception) {}
    }

    private val customCars = mutableStateListOf<Car>()

    val cars: List<Car>
        get() {
            if (_realtimeFirestoreCars.isEmpty()) {
                return sampleCars + customCars
            }
            val liveIds = _realtimeFirestoreCars.map { it.id }.toSet()
            val staticOtherCars = sampleCars.filter { car -> !liveIds.contains(car.id) }
            return _realtimeFirestoreCars + staticOtherCars + customCars
        }

    var currentLang by mutableStateOf(Lang.KZ)
        private set

    var isDarkMode by mutableStateOf(false)

    fun toggleDarkMode() {
        isDarkMode = !isDarkMode
    }

    var searchQuery by mutableStateOf("")
    var selectedCategory by mutableStateOf("Барлығы")
    var selectedCompanyFilter by mutableStateOf("Барлығы")
    var selectedSeatsFilter by mutableStateOf("Барлығы")
    var selectedBrand by mutableStateOf("Барлығы")
    var selectedBodyType by mutableStateOf("Барлығы")
    var selectedClass by mutableStateOf("Барлығы")
    var selectedTransmission by mutableStateOf("Барлығы")
    var selectedFuelType by mutableStateOf("Барлығы")
    var sortOrder by mutableStateOf(SortOrder.NONE)
    var isFilterDialogVisible by mutableStateOf(false)

    val allLabel: String
        get() = if (currentLang == Lang.KZ) "Барлығы" else "Все"

    val categories: List<String>
        get() = listOf(allLabel, "CashAuto", "Мото", "Эконом", "Кроссовер", "Бизнес", "Минивэн", "Lux")

    val companyFilterOptions: List<String>
        get() = listOf(allLabel) + CompanyData.allCompanies.map { it.name }

    private fun matchesCompany(car: Car, comp: String): Boolean {
        if (comp == "Барлығы" || comp == "Все") return true
        val cleanCarComp = car.company.replace(" ", "").lowercase()
        val cleanSelectedComp = comp.replace(" ", "").lowercase()
        return cleanCarComp.contains(cleanSelectedComp) ||
               cleanSelectedComp.contains(cleanCarComp) ||
               (cleanSelectedComp.contains("cashauto") && cleanCarComp.contains("cashauto")) ||
               (cleanSelectedComp.contains("nurauto") && cleanCarComp.contains("nurauto")) ||
               (cleanSelectedComp.contains("region") && cleanCarComp.contains("region")) ||
               (cleanSelectedComp.contains("qazqar") && cleanCarComp.contains("qazqar")) ||
               (cleanSelectedComp.contains("rvta") && cleanCarComp.contains("rvta"))
    }

    private fun matchesCat(car: Car, cat: String): Boolean = when (cat) {
        "CashAuto" -> car.company.replace(" ", "").contains("CashAuto", ignoreCase = true)
        "Мото" -> car.tags.contains("Мото")
        "Эконом" -> car.tags.contains("Эконом")
        "Кроссовер" -> car.tags.contains("Кроссовер")
        "Бизнес" -> car.tags.contains("Бизнес") || car.tags.contains("Седан")
        "Минивэн" -> car.tags.contains("Минивэн")
        "Lux" -> car.isLux || car.tags.contains("Lux")
        else -> true
    }

    private fun matchesBr(car: Car, brand: String): Boolean =
        car.name.startsWith(brand, ignoreCase = true) || car.name.contains(brand, ignoreCase = true)

    private fun matchesBody(car: Car, body: String): Boolean {
        val lowerName = car.name.lowercase()
        val lowerTags = car.tags.map { it.lowercase() }
        val lowerBody = body.lowercase()

        return when (lowerBody) {
            "седан" -> lowerTags.contains("седан") || lowerName.contains("camry") || lowerName.contains("solaris") || lowerName.contains("cobalt") || lowerName.contains("accent") || lowerName.contains("elantra") || lowerName.contains("rio") || lowerName.contains("k5") || lowerName.contains("cerato") || lowerName.contains("k8") || lowerName.contains("g90") || lowerName.contains("es 350")
            "кроссовер" -> lowerTags.contains("кроссовер") || lowerTags.contains("suv") || lowerName.contains("creta") || lowerName.contains("tucson") || lowerName.contains("bayon") || lowerName.contains("sportage") || lowerName.contains("seltos") || lowerName.contains("rx") || lowerName.contains("uni-k") || lowerName.contains("duster")
            "внедорожник" -> lowerTags.contains("внедорожник") || lowerTags.contains("4wd") || lowerName.contains("land cruiser") || lowerName.contains("prado") || lowerName.contains("lx") || lowerName.contains("escalade") || lowerName.contains("defender") || lowerName.contains("tank") || lowerName.contains("g63") || lowerName.contains("santafe") || lowerName.contains("santa fe")
            "хэтчбек" -> lowerTags.contains("хэтчбек") || lowerName.contains("i20") || lowerName.contains("i30") || lowerName.contains("fit") || lowerName.contains("golf")
            "лифтбек" -> lowerTags.contains("лифтбек") || lowerName.contains("rapid") || lowerName.contains("octavia") || lowerName.contains("arteon") || lowerName.contains("stinger")
            "универсал" -> lowerTags.contains("универсал") || lowerName.contains("rs6") || lowerName.contains("wagon") || lowerName.contains("touring")
            "купе" -> lowerTags.contains("купе") || lowerName.contains("m4") || lowerName.contains("challenger") || lowerName.contains("coupe") || lowerName.contains("cle")
            "кабриолет" -> lowerTags.contains("кабриолет") || lowerName.contains("mustang") || lowerName.contains("corvette") || lowerName.contains("cabrio") || lowerName.contains("convertible")
            "минивэн" -> lowerTags.contains("минивэн") || lowerName.contains("staria") || lowerName.contains("carnival") || lowerName.contains("sienna") || lowerName.contains("alphard") || lowerName.contains("viano") || lowerName.contains("custin")
            "пикап" -> lowerTags.contains("пикап") || lowerName.contains("hunter") || lowerName.contains("hilux") || lowerName.contains("f-150") || lowerName.contains("ram")
            "микроавтобус", "фургон" -> lowerTags.contains("газель") || lowerTags.contains("фургон") || lowerName.contains("газель") || lowerName.contains("3302") || lowerName.contains("transporter")
            "мото", "скутер" -> lowerTags.contains("мото") || lowerTags.contains("скутер") || lowerName.contains("samurai") || lowerName.contains("hornet") || lowerName.contains("panigale") || lowerName.contains("cfmoto") || lowerName.contains("ducati")
            else -> car.tags.any { it.contains(body, ignoreCase = true) } || car.name.contains(body, ignoreCase = true)
        }
    }

    private fun matchesCls(car: Car, cls: String): Boolean =
        if (cls == "Lux") car.isLux || car.tags.contains("Lux") else car.tags.any { it.contains(cls, ignoreCase = true) }

    private fun matchesSeat(car: Car, seat: String): Boolean = when (seat) {
        "2 орын", "2 места" -> car.seats.contains("2")
        "4–5 орын", "4-5 мест", "4–5 мест" -> car.seats.contains("4") || car.seats.contains("5")
        "7+ орын", "7+ мест" -> car.seats.contains("6") || car.seats.contains("7") || car.seats.contains("8") || car.seats.contains("11")
        else -> true
    }

    val brands: List<String>
        get() {
            val matching = cars.filter { car ->
                val matchesCategory = selectedCategory == "Барлығы" || selectedCategory == "Все" || matchesCat(car, selectedCategory)
                val matchesBodyType = selectedBodyType == "Барлығы" || selectedBodyType == "Все" || matchesBody(car, selectedBodyType)
                val matchesClass = selectedClass == "Барлығы" || selectedClass == "Все" || matchesCls(car, selectedClass)
                val matchesSeats = selectedSeatsFilter == "Барлығы" || selectedSeatsFilter == "Все" || matchesSeat(car, selectedSeatsFilter)
                matchesCategory && matchesBodyType && matchesClass && matchesSeats
            }
            val extracted = matching.map { it.name.trim().substringBefore(" ") }.distinct().filter { it.isNotBlank() }.sorted()
            return listOf(allLabel) + extracted
        }

    val bodyTypes: List<String>
        get() {
            val matching = cars.filter { car ->
                val matchesCategory = selectedCategory == "Барлығы" || selectedCategory == "Все" || matchesCat(car, selectedCategory)
                val matchesBrand = selectedBrand == "Барлығы" || selectedBrand == "Все" || matchesBr(car, selectedBrand)
                val matchesClass = selectedClass == "Барлығы" || selectedClass == "Все" || matchesCls(car, selectedClass)
                val matchesSeats = selectedSeatsFilter == "Барлығы" || selectedSeatsFilter == "Все" || matchesSeat(car, selectedSeatsFilter)
                matchesCategory && matchesBrand && matchesClass && matchesSeats
            }
            val allTypes = listOf(
                "Седан", "Кроссовер", "Внедорожник", "Хэтчбек", "Лифтбек",
                "Универсал", "Купе", "Кабриолет", "Минивэн", "Пикап",
                "Микроавтобус", "Мото"
            )
            val available = allTypes.filter { type ->
                matching.any { car -> matchesBody(car, type) }
            }
            return listOf(allLabel) + (if (available.isNotEmpty()) available else allTypes)
        }

    val vehicleClasses: List<String>
        get() {
            val matching = cars.filter { car ->
                val matchesCategory = selectedCategory == "Барлығы" || selectedCategory == "Все" || matchesCat(car, selectedCategory)
                val matchesBrand = selectedBrand == "Барлығы" || selectedBrand == "Все" || matchesBr(car, selectedBrand)
                val matchesBodyType = selectedBodyType == "Барлығы" || selectedBodyType == "Все" || matchesBody(car, selectedBodyType)
                val matchesSeats = selectedSeatsFilter == "Барлығы" || selectedSeatsFilter == "Все" || matchesSeat(car, selectedSeatsFilter)
                matchesCategory && matchesBrand && matchesBodyType && matchesSeats
            }
            val allClasses = listOf("Эконом", "Комфорт", "Комфорт+", "Бизнес", "Lux")
            val available = allClasses.filter { cls ->
                matching.any { car -> matchesCls(car, cls) }
            }
            return listOf(allLabel) + available
        }
    val seatsFilterOptions: List<String>
        get() = if (currentLang == Lang.KZ) listOf(allLabel, "2 орын", "4–5 орын", "7+ орын") else listOf(allLabel, "2 места", "4–5 мест", "7+ мест")

    val transmissionOptions: List<String>
        get() = listOf(allLabel, "Автомат", "Механика", "Редуктор", "Робот", "Вариатор")

    val fuelTypeOptions: List<String>
        get() = listOf(allLabel, "Бензин", "Дизель", "Электр", "Гибрид")

    private fun matchesTransmission(car: Car, trans: String): Boolean {
        if (trans == "Барлығы" || trans == "Все") return true
        return car.transmission.contains(trans, ignoreCase = true)
    }

    private fun matchesFuelType(car: Car, fuel: String): Boolean {
        if (fuel == "Барлығы" || fuel == "Все") return true
        return car.fuel.contains(fuel, ignoreCase = true)
    }

    val filteredCars: List<Car>
        get() {
            val list = cars.filter { car ->
                val matchesSearch = searchQuery.isBlank() ||
                    car.name.contains(searchQuery, ignoreCase = true) ||
                    car.company.contains(searchQuery, ignoreCase = true) ||
                    car.tags.any { it.contains(searchQuery, ignoreCase = true) }

                val matchesCategory = selectedCategory == "Барлығы" || selectedCategory == "Все" || matchesCat(car, selectedCategory)
                val matchesCompany = selectedCompanyFilter == "Барлығы" || selectedCompanyFilter == "Все" || matchesCompany(car, selectedCompanyFilter)
                val matchesSeats = selectedSeatsFilter == "Барлығы" || selectedSeatsFilter == "Все" || matchesSeat(car, selectedSeatsFilter)
                val matchesBrand = selectedBrand == "Барлығы" || selectedBrand == "Все" || matchesBr(car, selectedBrand)
                val matchesBodyType = selectedBodyType == "Барлығы" || selectedBodyType == "Все" || matchesBody(car, selectedBodyType)
                val matchesClass = selectedClass == "Барлығы" || selectedClass == "Все" || matchesCls(car, selectedClass)
                val matchesTrans = selectedTransmission == "Барлығы" || selectedTransmission == "Все" || matchesTransmission(car, selectedTransmission)
                val matchesFuel = selectedFuelType == "Барлығы" || selectedFuelType == "Все" || matchesFuelType(car, selectedFuelType)

                matchesSearch && matchesCategory && matchesCompany && matchesSeats && matchesBrand && matchesBodyType && matchesClass && matchesTrans && matchesFuel
            }

            return when (sortOrder) {
                SortOrder.PRICE_ASC -> list.sortedBy { it.pricePerHour }
                SortOrder.PRICE_DESC -> list.sortedByDescending { it.pricePerHour }
                SortOrder.NONE -> list
            }
        }

    fun resetFilters() {
        searchQuery = ""
        selectedCategory = allLabel
        selectedCompanyFilter = allLabel
        selectedSeatsFilter = allLabel
        selectedBrand = allLabel
        selectedBodyType = allLabel
        selectedClass = allLabel
        selectedTransmission = allLabel
        selectedFuelType = allLabel
        sortOrder = SortOrder.NONE
    }

    private val localTripHistory = mutableStateListOf<FirestoreRental>()
    private var firestoreTripHistory by mutableStateOf<List<FirestoreRental>>(emptyList())

    val tripHistory: List<FirestoreRental>
        get() {
            val combined = (localTripHistory + firestoreTripHistory).distinctBy { it.id.ifBlank { it.startTime.toString() } }
            return combined.sortedByDescending { it.startTime }
        }

    private val ownerEarnings = mutableStateMapOf<String, Int>()

    fun getOwnerEarnings(email: String): Int = ownerEarnings[email.trim().lowercase()] ?: 0

    val favoriteCarIds = mutableStateListOf<Int>()

    val favoriteCars: List<Car>
        get() = cars.filter { favoriteCarIds.contains(it.id) }

    fun isFavorite(carId: Int): Boolean = favoriteCarIds.contains(carId)

    fun toggleFavorite(carId: Int, userId: String = "guest_user") {
        if (favoriteCarIds.contains(carId)) {
            favoriteCarIds.remove(carId)
        } else {
            favoriteCarIds.add(carId)
        }
        syncFavoritesToFirestore(userId)
    }

    private fun syncFavoritesToFirestore(userId: String) {
        val uKey = if (userId.isBlank()) "guest_user" else userId.replace("[^a-zA-Z0-9_@.]".toRegex(), "_")
        viewModelScope.launch {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("favorites").document("user_$uKey")
                    .set(mapOf("carIds" to favoriteCarIds.toList()))
            } catch (_: Exception) {}
        }
    }

    fun loadFavorites(userId: String = "guest_user") {
        val uKey = if (userId.isBlank()) "guest_user" else userId.replace("[^a-zA-Z0-9_@.]".toRegex(), "_")
        viewModelScope.launch {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("favorites").document("user_$uKey")
                    .get()
                    .addOnSuccessListener { doc ->
                        if (doc.exists()) {
                            val list = (doc.get("carIds") as? List<*>)?.mapNotNull { (it as? Long)?.toInt() } ?: emptyList()
                            favoriteCarIds.clear()
                            favoriteCarIds.addAll(list)
                        }
                    }
            } catch (_: Exception) {}
        }
    }

    fun loadUserData(userId: String) {
        if (userId.isBlank()) return
        loadTripHistory(userId)
        loadFavorites(userId)
    }

    fun loadTripHistory(userId: String) {
        if (userId.isBlank()) return
        viewModelScope.launch {
            val res = rentalRepository.getRentalsForUser(userId)
            res.onSuccess { list ->
                firestoreTripHistory = list
            }
        }
    }

    fun addCustomCar(
        name: String,
        pricePerHour: Int,
        pricePerDay: Int?,
        location: String,
        imageUrl: String,
        seats: String = "5 орын",
        transmission: String = "Автомат",
        fuel: String = "Бензин AI-95",
        categoryClass: String = "Комфорт",
        isLux: Boolean = false,
        ownerName: String,
        ownerEmail: String,
        ownerKaspiNumber: String = ""
    ) {
        val newId = cars.maxOfOrNull { it.id }?.plus(1) ?: 100
        val tagsList = mutableListOf("Жеке авто", "P2P", categoryClass)
        if (isLux) tagsList.add("Lux")

        val newCar = Car(
            id = newId,
            name = name,
            company = "Жеке иесі: ${ownerName.ifBlank { "Пайдаланушы" }}",
            location = location.ifBlank { "Астана" },
            imageUrl = imageUrl.ifBlank { "https://images.unsplash.com/photo-1590362891991-f776e747a588?q=80&w=800" },
            tags = tagsList,
            seats = seats.ifBlank { "5 орын" },
            transmission = transmission.ifBlank { "Автомат" },
            fuel = fuel.ifBlank { "Бензин AI-95" },
            pricePerHour = pricePerHour,
            pricePerDay = pricePerDay,
            isLux = isLux,
            ownerEmail = ownerEmail.trim().lowercase(),
            ownerName = ownerName,
            ownerKaspiNumber = ownerKaspiNumber.ifBlank { "+7 (777) 000-00-00" }
        )
        customCars.add(0, newCar)

        // Upload custom car to Firestore 'cars' collection so it persists in cloud DB!
        viewModelScope.launch {
            try {
                val firestore = FirebaseFirestore.getInstance()
                val carMap = mapOf(
                    "id" to newCar.id,
                    "name" to newCar.name,
                    "company" to newCar.company,
                    "location" to newCar.location,
                    "imageUrl" to newCar.imageUrl,
                    "displayImageUrl" to newCar.displayImageUrl,
                    "tags" to newCar.tags,
                    "seats" to newCar.seats,
                    "transmission" to newCar.transmission,
                    "fuel" to newCar.fuel,
                    "pricePerHour" to newCar.pricePerHour,
                    "pricePerDay" to (newCar.pricePerDay ?: 0),
                    "isLux" to newCar.isLux,
                    "ownerEmail" to newCar.ownerEmail,
                    "ownerName" to newCar.ownerName,
                    "ownerKaspiNumber" to newCar.ownerKaspiNumber
                )
                firestore.collection("cars").document("car_${newCar.id}").set(carMap)
            } catch (_: Exception) {}
        }
    }

    var selectedCarId by mutableStateOf<Int?>(null)
        private set
    var tariff by mutableStateOf(Tariff.HOUR)
        private set
    var elapsedSeconds by mutableStateOf(0)
        private set
    var rentalActive by mutableStateOf(false)
        private set
    var rating by mutableStateOf(0)

    var frozenFinalPrice by mutableStateOf<Int?>(null)
        private set

    private var activeRentalId: String? = null
    private var timerJob: Job? = null

    val selectedCar: Car?
        get() = cars.firstOrNull { it.id == selectedCarId }

    fun setLanguage(lang: Lang) {
        if (currentLang != lang) {
            val oldAll = allLabel
            currentLang = lang
            val newAll = allLabel
            if (selectedCategory == oldAll) selectedCategory = newAll
            if (selectedSeatsFilter == oldAll) selectedSeatsFilter = newAll
            if (selectedBrand == oldAll) selectedBrand = newAll
            if (selectedBodyType == oldAll) selectedBodyType = newAll
            if (selectedClass == oldAll) selectedClass = newAll
        }
    }

    fun toggleLanguage() {
        setLanguage(if (currentLang == Lang.KZ) Lang.RU else Lang.KZ)
    }

    fun selectCar(id: Int) {
        selectedCarId = id
        tariff = Tariff.HOUR
    }

    fun changeTariff(t: Tariff) {
        val car = selectedCar ?: return
        if (t == Tariff.DAY && car.pricePerDay == null) return
        tariff = t
    }

    fun currentPrice(): Int {
        val car = selectedCar ?: return 0
        return if (tariff == Tariff.HOUR) car.pricePerHour else (car.pricePerDay ?: car.pricePerHour)
    }

    fun startRental(userId: String = "guest_user") {
        frozenFinalPrice = null
        rentalActive = true
        rentalStartTimeMillis = System.currentTimeMillis()

        val car = selectedCar
        if (car != null) {
            activeRentalStore.saveActiveRental(
                startTimeMillis = rentalStartTimeMillis,
                carId = car.id,
                tariffName = tariff.name,
                userId = userId,
                activeRentalId = ""
            )

            viewModelScope.launch {
                val firestoreRental = FirestoreRental(
                    userId = userId,
                    carId = car.id,
                    carName = car.name,
                    startTime = rentalStartTimeMillis,
                    status = "ACTIVE"
                )
                val res = rentalRepository.saveRental(firestoreRental)
                val id = res.getOrNull() ?: ""
                activeRentalId = id
                activeRentalStore.saveActiveRental(
                    startTimeMillis = rentalStartTimeMillis,
                    carId = car.id,
                    tariffName = tariff.name,
                    userId = userId,
                    activeRentalId = id
                )
                loadUserData(userId)
            }
        }
        startLiveTicker()
    }

    fun updateLiveTicker() {
        if (rentalActive && rentalStartTimeMillis > 0L) {
            val now = System.currentTimeMillis()
            if (now >= rentalStartTimeMillis) {
                elapsedSeconds = ((now - rentalStartTimeMillis) / 1000L).toInt()
            }
        }
    }

    private fun startLiveTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (rentalActive) {
                updateLiveTicker()
                delay(1000)
            }
        }
    }

    fun stopTripAccrual() {
        if (frozenFinalPrice == null) {
            frozenFinalPrice = liveAccruedPrice()
        }
    }

    fun liveAccruedPrice(): Int {
        val frozen = frozenFinalPrice
        if (frozen != null) return frozen

        val base = currentPrice()
        val sec = elapsedSeconds
        val divisor = if (tariff == Tariff.HOUR) 3600.0 else 86400.0
        return ((base / divisor) * sec).toInt()
    }

    fun finishRental(userId: String = "guest_user") {
        updateLiveTicker()
        stopTripAccrual()
        rentalActive = false
        timerJob?.cancel()
        activeRentalStore.clearActiveRental()

        val rId = activeRentalId
        val finalPrice = liveAccruedPrice()
        val car = selectedCar
        val totalSec = elapsedSeconds

        val completedRental = FirestoreRental(
            id = if (!rId.isNullOrBlank()) rId else "rental_${System.currentTimeMillis()}",
            userId = userId,
            carId = car?.id ?: 0,
            carName = car?.name ?: "Көлік",
            startTime = if (rentalStartTimeMillis > 0) rentalStartTimeMillis else System.currentTimeMillis() - (totalSec * 1000L),
            endTime = System.currentTimeMillis(),
            totalPrice = finalPrice,
            status = "FINISHED"
        )
        localTripHistory.add(0, completedRental)

        if (car != null && car.ownerEmail.isNotBlank()) {
            val key = car.ownerEmail.trim().lowercase()
            val current = ownerEarnings[key] ?: 0
            ownerEarnings[key] = current + finalPrice
        }

        if (!rId.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    rentalRepository.finishRental(rId, finalPrice)
                    loadUserData(userId)
                } catch (_: Exception) {}
            }
        }

        rentalStartTimeMillis = 0L
    }

    fun elapsedFormatted(): String {
        val totalSec = elapsedSeconds
        val hours = totalSec / 3600
        val mins = (totalSec % 3600) / 60
        val secs = totalSec % 60

        return if (hours > 0) {
            String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
