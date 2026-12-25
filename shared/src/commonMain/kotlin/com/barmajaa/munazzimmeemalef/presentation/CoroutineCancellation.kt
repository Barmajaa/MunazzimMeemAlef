package com.barmajaa.munazzimmeemalef.presentation

import kotlinx.coroutines.CancellationException

internal fun Exception.rethrowIfCancellation() {
    if (this is CancellationException) throw this
}