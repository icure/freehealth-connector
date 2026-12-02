package org.taktik.freehealth.middleware.web

import io.sentry.Sentry
import io.sentry.event.UserBuilder
import org.slf4j.MDC
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import org.taktik.freehealth.middleware.sentry.SentryRequestTags
import java.util.UUID
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

@Component
class MdcInterceptor : HandlerInterceptor {

    override fun preHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any
    ): Boolean {

        // The Sentry context is thread-bound; never inherit tags from a previous request on this thread
        Sentry.clearContext()

        val correlationId  : String = request.getHeader("X-Correlation-Id")
            ?.takeIf { it.isNotBlank() }
            ?: UUID.randomUUID().toString()

        MDC.put("correlationId", correlationId)
        Sentry.getContext().addTag("trace_id", correlationId)
        Sentry.getContext().addExtra("correlationId", correlationId)

        // Searchable tags: company, keystoreId, sap_id, userAgent, requestPath, service, operation
        val tags = SentryRequestTags.tagsFor(request, handler)
        tags.forEach { (name, value) -> Sentry.getContext().addTag(name, value) }
        // user.id is the shared customer key across components (see the Sentry L3 logging page)
        tags[SentryRequestTags.TAG_SAP_ID]?.let { Sentry.getContext().user = UserBuilder().setId(it).build() }

        val company : String = request.getHeader("X-Company")
            ?.takeIf { it.isNotBlank() }
            ?: "NA"

        MDC.put("company", company)
        Sentry.getContext().addExtra("company", company)

        val keystoreID : String? = request.getHeader("X-FHC-keystoreId")
            ?.takeIf { it.isNotBlank() }

        MDC.put("keystoreId", keystoreID)
        Sentry.getContext().addExtra("keystoreId", keystoreID)

        val debug: Boolean = request.getHeader("X-FHC-debug")
            ?.takeIf { it.isNotBlank() }
            ?.equals("true", ignoreCase = true)
            ?: false

        MDC.put("debug", debug.toString())
        Sentry.getContext().addExtra("debug", debug.toString())

        val userAgent : String? = request.getHeader("X-User-Agent")
            ?.takeIf { it.isNotBlank() }

        MDC.put("userAgent", userAgent)
        Sentry.getContext().addExtra("userAgent", userAgent)

        val startTime: String? = request.getAttribute("startTime")
            ?.takeIf { it.toString().isNotBlank() }
            ?.toString()

        MDC.put("startTime", startTime)
        Sentry.getContext().addExtra("startTime", startTime)

        // Route template, not the raw URI: the URI contains the patient SSIN (/eattestv3/send/{patientSsin})
        val requestPath = tags.getValue(SentryRequestTags.TAG_REQUEST_PATH)
        MDC.put("requestPath", requestPath)
        Sentry.getContext().addExtra("requestPath", requestPath)

        return true
    }

    override fun afterCompletion(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
        ex: Exception?
    ) {
        MDC.clear()
        Sentry.clearContext()
    }
}
