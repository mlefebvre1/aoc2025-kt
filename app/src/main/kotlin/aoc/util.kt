package aoc

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.request.header

suspend fun fetchPuzzleInput(puzzleNumber: Int): String {
    val client = HttpClient(CIO)
    val  envName = "AOC_2025_TOKEN";
    val aoc_token = System.getenv(envName)?: error("Missing required environment variable: $envName")
    val url = "https://adventofcode.com/2025/day/$puzzleNumber/input"
    val response = client.get(url){header("Cookie", aoc_token)}
    return  response.body<String>()
}
