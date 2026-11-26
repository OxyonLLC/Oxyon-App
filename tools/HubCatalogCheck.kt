package io.oxyon.hub
import org.json.JSONObject
import java.io.File

fun main() {
    fun asset(name: String) = JSONObject(File("app/src/main/assets/" + name).readText())
    val catalog = decodeCatalog(asset("registry.json"), asset("head.json"))
    check(catalog.observation.network == "Mainnet")
    check(catalog.observation.height == 2089157L)
    check(catalog.observation.date == java.time.Instant.ofEpochMilli(1794720962872).toString())
    check(JSONObject(catalog.observation.response).getJSONObject("head").getLong("n") == catalog.observation.height)
    check(catalog.entries.single { it.id == "xl1-head-api" }.path == "/api/xl1/v1/mainnet/head")
    catalog.entries.forEach { check(companyUrl(it.path) != null) }
    listOf("//elsewhere.example","/a/../b","/%2fadmin","/a?token=x").forEach { check(companyUrl(it)==null) }
    check(runCatching { decodeCatalog(asset("registry.json"),asset("head.json").put("net","sequence")) }.isFailure)
    println("Hub offline catalog, network, timestamp, API excerpt and destination checks passed")
}
