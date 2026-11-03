package org.snippet.asset.service.server

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import reactor.core.publisher.SignalType

/**
 * Logs the outcome of every request once it has completed, with the final status code
 * and how long it took. (Reading the status right after `chain.filter` returns is too
 * early: the response hasn't been produced yet.)
 */
@Component
class RequestLogFilter : WebFilter {

    private val logger = LoggerFactory.getLogger(RequestLogFilter::class.java)

    override fun filter(exchange: ServerWebExchange, chain: WebFilterChain): Mono<Void> {
        val request = exchange.request
        val start = System.nanoTime()
        return chain.filter(exchange).doFinally { signal ->
            val millis = (System.nanoTime() - start) / 1_000_000
            val status = exchange.response.statusCode ?: "unknown"
            val message = "${request.method} ${request.uri} - $status (${millis}ms)"
            when {
                signal == SignalType.ON_ERROR -> logger.error("$message [error]")
                signal == SignalType.CANCEL -> logger.warn("$message [cancelled]")
                exchange.response.statusCode?.is5xxServerError == true -> logger.error(message)
                exchange.response.statusCode?.is4xxClientError == true -> logger.warn(message)
                else -> logger.info(message)
            }
        }
    }
}
