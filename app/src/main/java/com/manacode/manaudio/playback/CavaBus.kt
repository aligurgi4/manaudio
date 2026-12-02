package com.manacode.manaudio.playback

import com.manacode.manaudio.data.CavaFrame
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CavaBus {
    private val _frame = MutableStateFlow(CavaFrame())
    val frame: StateFlow<CavaFrame> = _frame.asStateFlow()

    fun publish(frame: CavaFrame) {
        _frame.value = frame
    }

    fun reset() {
        _frame.value = CavaFrame()
    }
}
