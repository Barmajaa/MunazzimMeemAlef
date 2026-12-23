package com.barmajaa.munazzimmeemalef.domain

import com.barmajaa.munazzimmeemalef.platform.getPlatform

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return sayHello(platform.name)
    }
}