package sh.adamcooper.infrastructure

import io.ktor.util.logging.KtorSimpleLogger
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

object Robots {
    private const val ROBOTS_TXT_URL =
        "https://raw.githubusercontent.com/ai-robots-txt/ai.robots.txt/refs/heads/main/robots.txt"

    private var lastRobotsRefresh = Clock.System.now()

    private val log = KtorSimpleLogger("robots.txt")

    var robotsTXT = refreshRobotsTXT() ?: ""
        get() {
            if (Clock.System.now() < this.lastRobotsRefresh + 1.hours) {
                return field
            }

            this.log.info("Refreshing robots.txt")
            this.lastRobotsRefresh = Clock.System.now()
            refreshRobotsTXT()?.let { field = it }

            return field
        }
        private set

    private fun refreshRobotsTXT(): String? {
        val httpClient = HttpClient.newHttpClient()
        val request = HttpRequest.newBuilder(URI.create(ROBOTS_TXT_URL)).build()
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() >= 400) {
            return null
        }

        return response.body()
    }
}
