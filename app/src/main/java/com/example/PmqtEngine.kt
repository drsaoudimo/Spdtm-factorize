package com.example

import kotlinx.coroutines.yield
import kotlinx.coroutines.isActive
import kotlinx.coroutines.currentCoroutineContext
import java.math.BigInteger
import java.util.BitSet
import java.util.concurrent.ThreadLocalRandom

object PmqtEngine {
    private val primes100k by lazy { sievePrimes(100000) }

    suspend fun factorize(input: String): Map<BigInteger, Int> {
        if (input.length > 1000) throw IllegalArgumentException("Input too large")
        val n = BigInteger(input)
        if (n <= BigInteger.ONE) return emptyMap()

        val factors = mutableMapOf<BigInteger, Int>()
        var temp = n

        // Trial division for small primes
        for (p in primes100k) {
            val bp = BigInteger.valueOf(p.toLong())
            while (temp.remainder(bp) == BigInteger.ZERO) {
                factors[bp] = factors.getOrDefault(bp, 0) + 1
                temp /= bp
                yield()
            }
            if (temp == BigInteger.ONE) break
        }

        if (temp > BigInteger.ONE) {
            factorRecursive(temp, factors)
        }

        return factors.toSortedMap()
    }

    private suspend fun factorRecursive(n: BigInteger, factors: MutableMap<BigInteger, Int>) {
        if (!currentCoroutineContext().isActive) return
        if (n == BigInteger.ONE) return
        if (n.isProbablePrime(20)) {
            factors[n] = factors.getOrDefault(n, 0) + 1
            return
        }

        var d = pollardRho(n)
        while (d == n) {
            yield()
            d = pollardRho(n)
        }

        factorRecursive(d, factors)
        factorRecursive(n / d, factors)
    }

    private suspend fun pollardRho(n: BigInteger): BigInteger {
        if (n.remainder(BigInteger.TWO) == BigInteger.ZERO) return BigInteger.TWO
        val random = ThreadLocalRandom.current()
        while (true) {
            yield()
            val c = BigInteger(n.bitLength(), random).mod(n).add(BigInteger.ONE)
            val f: (BigInteger) -> BigInteger = { x -> x.pow(2).add(c).mod(n) }
            var x = BigInteger(n.bitLength(), random).mod(n).add(BigInteger.TWO)
            var y = x
            var d = BigInteger.ONE
            var i = 0
            while (d == BigInteger.ONE) {
                if (i++ % 100 == 0) yield()
                x = f(x)
                y = f(f(y))
                d = (x - y).abs().gcd(n)
            }
            if (d != n) return d
        }
    }

    suspend fun nthPrime(input: String): String {
        if (input.length > 20) throw IllegalArgumentException("Input too large")
        val nValue = input.toLongOrNull() ?: throw IllegalArgumentException("Invalid Input")
        if (nValue <= 0) throw IllegalArgumentException("N must be positive")
        
        if (nValue <= 2000000L) {
            val u = dusartUpper(nValue)
            val primes = sievePrimes(u)
            return primes[(nValue - 1).toInt()].toString()
        }

        // Big-n strategy estimating using PNT
        val n = nValue.toDouble()
        var x = n * (Math.log(n) + Math.log(Math.log(n)))
        for (k in 0..4) {
            val lx = Math.log(x)
            val piEst = x / lx
            x += (n - piEst) * lx
        }
        
        var bn = BigInteger.valueOf(Math.round(x))
        if (bn < BigInteger.TWO) bn = BigInteger.TWO
        if (bn.remainder(BigInteger.TWO) == BigInteger.ZERO) bn += BigInteger.ONE
        
        while (!bn.isProbablePrime(20)) {
            bn += BigInteger.TWO
            yield()
        }
        
        return bn.toString() + " (≈ PNT Estimate)"
    }

    private fun dusartUpper(n: Long): Int {
        if (n < 6) return listOf(0, 2, 3, 5, 7, 11)[n.toInt()]
        val ln = Math.log(n.toDouble())
        val lln = Math.log(ln)
        return Math.ceil(n * (ln + lln)).toInt()
    }

    private fun sievePrimes(limit: Int): IntArray {
        if (limit < 2) return IntArray(0)
        val isPrime = BitSet(limit + 1)
        isPrime.set(2, limit + 1)
        
        var count = 0
        val maxTarget = Math.sqrt(limit.toDouble()).toInt()
        for (p in 2..maxTarget) {
            if (isPrime.get(p)) {
                var i = p * p
                while (i <= limit) {
                    isPrime.clear(i)
                    i += p
                }
            }
        }
        
        for (p in 2..limit) {
            if (isPrime.get(p)) count++
        }
        
        val primes = IntArray(count)
        var idx = 0
        for (p in 2..limit) {
            if (isPrime.get(p)) {
                primes[idx++] = p
            }
        }
        return primes
    }

    suspend fun checkPrimality(input: String): Boolean {
        if (input.length > 5000) throw IllegalArgumentException("Input too large")
        val n = BigInteger(input)
        if (n <= BigInteger.ONE) return false
        yield()
        return n.isProbablePrime(20)
    }
}
