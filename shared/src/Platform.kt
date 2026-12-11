package com.thawdezin.itpec

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
