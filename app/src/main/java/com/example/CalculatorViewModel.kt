package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigInteger
import java.util.BitSet

data class LogEntry(
    val status: String,
    val colorType: Int, // 0: Success, 1: Processing, 2: Error
    val detail: String,
    val secondaryDetail: String
)

class CalculatorViewModel : ViewModel() {
    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs: StateFlow<List<LogEntry>> = _logs.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private fun addLog(entry: LogEntry) {
        val currentLogs = _logs.value.toMutableList()
        currentLogs.add(0, entry)
        if (currentLogs.size > 50) currentLogs.removeLast()
        _logs.value = currentLogs
    }

    fun processInput(input: String, toolType: Int) {
        val sanitized = input.trim().replace(Regex("[^0-9]"), "")
        if (sanitized.isBlank()) return
        
        when (toolType) {
            0 -> factorize(sanitized)
            1 -> nthPrime(sanitized)
            2 -> checkPrimality(sanitized)
        }
    }

    private fun factorize(input: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            addLog(LogEntry("⚡ معالجة", 1, "Factorizing...", "n=$input"))
            val result = withContext(Dispatchers.Default) {
                try {
                    val factors = PmqtEngine.factorize(input)
                    if (factors.isEmpty()) "Invalid or <= 1"
                    else formatFactorization(factors)
                } catch (e: Throwable) {
                    "Invalid Input"
                }
            }
            val isError = result.startsWith("Error") || result.startsWith("Invalid") || result.contains("too large") || result.contains("not prime")
            addLog(LogEntry(if (isError) "✗ خطأ" else "✓ مكتمل", if (isError) 2 else 0, result, "n=$input"))
            _isProcessing.value = false
        }
    }

    private fun formatFactorization(factors: Map<BigInteger, Int>): String {
        val superscripts = arrayOf("⁰", "¹", "²", "³", "⁴", "⁵", "⁶", "⁷", "⁸", "⁹")
        fun toSuperscript(num: Int): String {
            return num.toString().map { if (it in '0'..'9') superscripts[it - '0'] else it }.joinToString("")
        }
        return factors.entries.joinToString(" × ") {
            if (it.value > 1) "${it.key}${toSuperscript(it.value)}" else "${it.key}"
        }
    }

    private fun nthPrime(input: String) {
        viewModelScope.launch {
            _isProcessing.value = true
            addLog(LogEntry("⚡ معالجة", 1, "Calculating P($input)", "Prime N"))
            val result = withContext(Dispatchers.Default) {
                try {
                    PmqtEngine.nthPrime(input)
                } catch (e: Throwable) {
                    "Invalid Input"
                }
            }
            val isError = result.contains("Invalid") || result.contains("must be")
            addLog(LogEntry(if (isError) "✗ خطأ" else "✓ مكتمل", if (isError) 2 else 0, result, "P($input)"))
             _isProcessing.value = false
        }
    }

    private fun checkPrimality(input: String) {
         viewModelScope.launch {
             _isProcessing.value = true
             addLog(LogEntry("⚡ معالجة", 1, "Testing Primality", "n=$input"))
             val result = withContext(Dispatchers.Default) {
                 try {
                     if (input.isBlank()) throw IllegalArgumentException()
                     val isPrime = PmqtEngine.checkPrimality(input)
                     if (isPrime) "Prime" else "Composite"
                 } catch (e: Throwable) {
                     "Invalid Input"
                 }
             }
             val isError = result.contains("Invalid") || result.contains("Neither")
             val status = when(result) {
                 "Prime" -> "✓ أولي"
                 "Composite" -> "✗ مركب"
                 else -> "✗ خطأ"
             }
             addLog(LogEntry(status, if (result == "Prime") 0 else 2, result, "n=$input"))
             _isProcessing.value = false
         }
    }
}
