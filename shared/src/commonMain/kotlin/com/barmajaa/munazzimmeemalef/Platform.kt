package com.barmajaa.munazzimmeemalef

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform