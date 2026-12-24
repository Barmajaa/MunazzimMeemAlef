package com.barmajaa.munazzimmeemalef.platform

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun currentTimeMillis(): Long