package com.binitech.alerts.adapters.inbound.web

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

interface AlertStream {
    fun subscribe(): SseEmitter

    fun heartbeat()
}

class TooManySubscribersException : RuntimeException("Muitos apps conectados ao stream de alertas.")
