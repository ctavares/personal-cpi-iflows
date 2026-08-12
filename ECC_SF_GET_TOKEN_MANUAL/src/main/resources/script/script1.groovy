import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import java.time.Instant

def Message processData(Message message) {

    def reader = message.getBody(java.io.Reader)

    // Default: precisa de novo token
    String needNewToken = "true"   // ✅ String explícita
    def cachedToken = null

    if (reader != null) {
        try {
            def bodyText = reader.text()

            if (bodyText && bodyText.trim() != "") {
                def cached = new JsonSlurper().parseText(bodyText)

                def tokenValue     = cached?.access_token
                def expiresAt      = cached?.expires_at
                def nowEpoch       = Instant.now().toEpochMilli()
                def safetyMarginMs = 5 * 60 * 1000L

                if (tokenValue && expiresAt) {
                    if ((expiresAt.toLong() - safetyMarginMs) > nowEpoch) {
                        needNewToken = "false"   // ✅ String explícita
                        cachedToken  = tokenValue
                    }
                }
            }
        } catch (Exception e) {
            needNewToken = "true"   // ✅ String explícita
        }
    }

    message.setProperty("P_NeedNewToken", needNewToken)

    if (needNewToken == "false" && cachedToken) {
        // ✅ Setar como PROPERTY
        message.setProperty("P_SF_AccessToken", cachedToken)
        // ✅ Setar como HEADER para trafegar via ProcessDirect
        message.setHeader("H_SF_AccessToken", cachedToken)
    }

    message.setBody("")
    return message
}