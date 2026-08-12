import com.sap.gateway.ip.core.customdev.util.Message
import groovy.json.JsonSlurper
import groovy.json.JsonBuilder
import java.time.Instant

def Message processData(Message message) {

    def reader = message.getBody(java.io.Reader)  // ✅ Reader

    if (reader == null) {
        throw new Exception("Resposta vazia ao solicitar token do Salesforce")
    }

    def json = new JsonSlurper().parse(reader)     // ✅ parse com Reader

    if (!json.access_token) {
        throw new Exception("access_token não encontrado na resposta do Salesforce")
    }

    def accessToken  = json.access_token
    def expiresInSec = json.expires_in ? json.expires_in.toLong() : 7200L
    def issuedAtMs   = json.issued_at ? json.issued_at.toLong() : Instant.now().toEpochMilli()
    //def nowEpoch     = Instant.now().toEpochMilli()
    def expiresAtMs  = issuedAtMs  + (expiresInSec * 1000L)

    def cacheEntry = [
        access_token : accessToken,
        token_type   : json.token_type ?: "Bearer",
        expires_in   : expiresInSec,
        expires_at   : expiresAtMs,
        issued_at    : issuedAtMs,
        instance_url : json.instance_url ?: ""
    ]

    message.setProperty("P_SF_AccessToken", accessToken)
    message.setHeader("H_SF_AccessToken", accessToken)
    message.setBody(new JsonBuilder(cacheEntry).toPrettyString())

    return message
}