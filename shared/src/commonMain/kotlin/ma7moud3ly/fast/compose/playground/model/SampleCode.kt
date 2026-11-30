package ma7moud3ly.fast.compose.playground.model

/** TEMP FONT TEST (2026-11-30): the code a new visitor starts with. Restore the old Welcome code when the test is done. */
internal val SAMPLE_CODE = """
// Font test: in a monospace font, 10 i's and 10 W's are the same width.
// Test 2 below uses R.font.mono, fed by the host in PlaygroundContent.kt.
// Test 1 is the strip above the preview, drawn by the host itself.

@Preview(showBackground = true)
@Composable
fun FontTest() {
    val mono = FontFamily(Font(R.font.mono))
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Test 2 - preview uses R.font.mono:", color = Color.Gray)
        Text("iiiiiiiiii", fontFamily = mono, fontSize = 32.sp)
        Text("WWWWWWWWWW", fontFamily = mono, fontSize = 32.sp)
        Text("News", fontFamily = mono, fontSize = 32.sp)
        Text("News", fontFamily = FontFamily.Serif, fontSize = 32.sp)
    }
}
""".trimIndent()
