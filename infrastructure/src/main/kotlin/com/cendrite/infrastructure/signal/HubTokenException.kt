package com.cendrite.infrastructure.signal

import com.cendrite.domain.common.Error

internal class HubTokenException(val error: Error) : Exception(error.code)
