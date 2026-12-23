package dev.cathoderaytube.cryptobench

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale
import java.util.concurrent.Executors

import dev.moq.benchmarkSecureRoundTrip

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var runButton: Button
    private lateinit var output: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        runButton = Button(this).apply {
            text = "Run benchmark"
        }
        output = TextView(this).apply {
            text = "Ready"
            textSize = 16f
            setTextIsSelectable(true)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(24, 24, 24, 24)
            addView(
                runButton,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
            addView(
                output,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = 16
                }
            )
        }

        setContentView(ScrollView(this).apply { addView(layout) })

        runButton.setOnClickListener {
            runButton.isEnabled = false
            output.text = "Running benchmark…"

            worker.execute {
                val displayText = try {
                    val result = benchmarkSecureRoundTrip()
                    formatResult(result)
                } catch (e: Throwable) {
                    "Benchmark failed:\n${e.message ?: e::class.java.simpleName}"
                }

                runOnUiThread {
                    output.text = displayText
                    runButton.isEnabled = true
                }
            }
        }
    }

    private fun formatResult(result: dev.moq.CryptoBenchResult): String =
        buildString {
            appendLine("Round-trip check: ${if (result.roundTripOk) "PASS" else "FAIL"}")
            appendLine("Samples: ${result.samples.size}")
            appendLine()

            result.samples.forEach { sample ->
                appendLine(sample.label)
                appendLine("Payload: ${sample.payloadBytes} bytes")
                appendLine("Iterations: ${sample.iterations}")

                val iterations = sample.iterations.toDouble()
                if (iterations > 0.0) {
                    val encryptAvgUs =
                        sample.encryptNs.toDouble() / iterations / 1_000.0
                    val decryptAvgUs =
                        sample.decryptNs.toDouble() / iterations / 1_000.0

                    appendLine(
                        "Encrypt total: ${
                            "%.3f".format(Locale.US, sample.encryptNs.toDouble() / 1_000_000.0)
                        } ms"
                    )
                    appendLine(
                        "Encrypt average: ${
                            "%.2f".format(Locale.US, encryptAvgUs)
                        } µs/iteration"
                    )
                    appendLine(
                        "Decrypt total: ${
                            "%.3f".format(Locale.US, sample.decryptNs.toDouble() / 1_000_000.0)
                        } ms"
                    )
                    appendLine(
                        "Decrypt average: ${
                            "%.2f".format(Locale.US, decryptAvgUs)
                        } µs/iteration"
                    )
                } else {
                    appendLine("No iterations recorded")
                }

                appendLine()
            }
        }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
