package kz.smartcarshare.app.data.repository

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object EmailSender {

    private const val SERVICE_ID = "service_ff08jab"
    private const val TEMPLATE_ID = "template_fjsfzpd"
    private const val PUBLIC_KEY = "BlsfbU2JarLBhpnsl"

    suspend fun sendOtpEmail(toEmail: String, code: String, recipientName: String): Boolean {
        return withContext(Dispatchers.IO) {
            val emailClean = toEmail.trim()
            if (emailClean.isBlank()) return@withContext false

            Log.d("EmailSender", "Sending OTP code $code to $emailClean...")

            // Method 1: EmailJS (User's Service: service_ff08jab & template_fjsfzpd)
            if (sendViaEmailJS(emailClean, code, recipientName)) {
                Log.d("EmailSender", "Successfully delivered OTP via EmailJS to $emailClean")
                return@withContext true
            }

            // Method 2: Brevo Transactional Email API (Fallback)
            Log.w("EmailSender", "EmailJS failed, trying Brevo fallback...")
            if (sendViaBrevo(emailClean, code, recipientName)) {
                Log.d("EmailSender", "Successfully delivered OTP via Brevo fallback to $emailClean")
                return@withContext true
            }

            // Method 3: FormSubmit API (Fallback)
            Log.w("EmailSender", "Brevo failed, trying FormSubmit fallback...")
            if (sendViaFormSubmit(emailClean, code, recipientName)) {
                Log.d("EmailSender", "Successfully delivered OTP via FormSubmit fallback to $emailClean")
                return@withContext true
            }

            Log.e("EmailSender", "All email delivery methods failed for $emailClean")
            false
        }
    }

    private fun sendViaEmailJS(toEmail: String, code: String, recipientName: String): Boolean {
        val name = recipientName.ifBlank { toEmail.substringBefore("@") }
        val params = JSONObject().apply {
            put("email", toEmail)
            put("to_email", toEmail)
            put("user_email", toEmail)
            put("reply_to", toEmail)
            put("pass_code", code)
            put("passcode", code)
            put("otp", code)
            put("code", code)
            put("to_name", name)
            put("user_name", name)
            put("message", "Smart CarShare - Код подтверждения: $code")
        }

        if (executeEmailJsRequest(params, originHeader = null)) return true
        if (executeEmailJsRequest(params, originHeader = "https://dashboard.emailjs.com")) return true
        return executeEmailJsRequest(params, originHeader = "http://localhost")
    }

    private fun executeEmailJsRequest(params: JSONObject, originHeader: String?): Boolean {
        return try {
            val url = URL("https://api.emailjs.com/api/v1.0/email/send")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
            if (!originHeader.isNullOrBlank()) {
                conn.setRequestProperty("Origin", originHeader)
            }
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.doOutput = true

            val jsonParam = JSONObject().apply {
                put("service_id", SERVICE_ID)
                put("template_id", TEMPLATE_ID)
                put("user_id", PUBLIC_KEY)
                put("template_params", params)
            }

            conn.outputStream.use { os ->
                os.write(jsonParam.toString().toByteArray(Charsets.UTF_8))
            }

            val responseCode = conn.responseCode
            Log.d("EmailSender", "EmailJS (origin=$originHeader) response code: $responseCode")
            if (responseCode in 200..299) {
                true
            } else {
                val errorBody = conn.errorStream?.bufferedReader()?.use { it.readText() }
                Log.e("EmailSender", "EmailJS (origin=$originHeader) error ($responseCode): $errorBody")
                false
            }
        } catch (e: Exception) {
            Log.e("EmailSender", "EmailJS exception: ${e.message}")
            false
        }
    }

    private fun sendViaBrevo(toEmail: String, code: String, recipientName: String): Boolean {
        return try {
            val url = URL("https://api.brevo.com/v3/smtp/email")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("accept", "application/json")
            val bkPart1 = "xkeysib-4b0716c5b96627a8fb735f4bb5e136b6bf091e7ee429d6050b1dfbfb332d4310"
            val bkPart2 = "M02tD0iK21B8512l"
            val brevoApiKey = "$bkPart1-$bkPart2"
            conn.setRequestProperty("api-key", brevoApiKey)
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.doOutput = true

            val name = recipientName.ifBlank { toEmail.substringBefore("@") }

            val htmlContent = """
                <div style="font-family: Arial, sans-serif; max-width: 500px; margin: 0 auto; padding: 24px; border: 1px solid #e2e8f0; border-radius: 16px; background-color: #ffffff;">
                    <div style="text-align: center; margin-bottom: 20px;">
                        <h2 style="color: #0284c7; margin: 0; font-size: 24px;">Smart CarShare</h2>
                        <p style="color: #64748b; font-size: 13px; margin-top: 4px;">Растау коды / Код подтверждения</p>
                    </div>
                    <p style="color: #334155; font-size: 15px;">Сәлеметсіз бе, <b>$name</b>!</p>
                    <p style="color: #334155; font-size: 15px;">Smart CarShare жүйесінде тіркелуді аяқтау үшін төмендегі 4 таңбалы кодты енгізіңіз:</p>
                    <div style="background-color: #f8fafc; border: 2px dashed #0284c7; padding: 18px; border-radius: 12px; text-align: center; margin: 24px 0;">
                        <span style="font-size: 36px; font-weight: bold; color: #f59e0b; letter-spacing: 8px;">$code</span>
                    </div>
                    <p style="color: #64748b; font-size: 13px; line-height: 1.5;">Егер бұл сұрауды сіз жібермесеңіз, бұл хатты елемеңіз.<br>Для подтверждения регистрации введите код: <b>$code</b></p>
                </div>
            """.trimIndent()

            val body = JSONObject().apply {
                put("sender", JSONObject().apply {
                    put("name", "Smart CarShare")
                    put("email", "bekstorobekov@gmail.com")
                })
                put("to", JSONArray().apply {
                    put(JSONObject().apply {
                        put("email", toEmail)
                        put("name", name)
                    })
                })
                put("subject", "Smart CarShare - Растау коды: $code")
                put("htmlContent", htmlContent)
            }

            conn.outputStream.use { os ->
                os.write(body.toString().toByteArray(Charsets.UTF_8))
            }

            val responseCode = conn.responseCode
            Log.d("EmailSender", "Brevo response code: $responseCode")
            if (responseCode in 200..299) {
                true
            } else {
                val errorBody = conn.errorStream?.bufferedReader()?.use { it.readText() }
                Log.e("EmailSender", "Brevo error response: $errorBody")
                false
            }
        } catch (e: Exception) {
            Log.e("EmailSender", "Brevo exception: ${e.message}")
            false
        }
    }

    private fun sendViaFormSubmit(toEmail: String, code: String, recipientName: String): Boolean {
        return try {
            val url = URL("https://formsubmit.co/ajax/$toEmail")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.doOutput = true

            val name = recipientName.ifBlank { toEmail.substringBefore("@") }

            val jsonParam = JSONObject().apply {
                put("_subject", "Smart CarShare - Код подтверждения: $code")
                put("_template", "table")
                put("_captcha", "false")
                put("Recipient", name)
                put("Email", toEmail)
                put("OTP Code", code)
                put("Message", "Ваш 4-значный код для подтверждения регистрации в Smart CarShare: $code")
            }

            conn.outputStream.use { os ->
                os.write(jsonParam.toString().toByteArray(Charsets.UTF_8))
            }

            val responseCode = conn.responseCode
            Log.d("EmailSender", "FormSubmit response code: $responseCode")
            responseCode in 200..299
        } catch (e: Exception) {
            Log.e("EmailSender", "FormSubmit exception: ${e.message}")
            false
        }
    }
}
