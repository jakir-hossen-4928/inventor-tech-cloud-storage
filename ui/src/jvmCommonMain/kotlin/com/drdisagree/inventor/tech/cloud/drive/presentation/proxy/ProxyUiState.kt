package com.drdisagree.inventor.tech.cloud.drive.presentation.proxy

import com.drdisagree.inventor.tech.cloud.drive.domain.model.ProxyServer

data class ProxyUiState(
    val proxies: List<ProxyServer> = emptyList(),
    val enabled: Boolean = false,
    val loading: Boolean = true,
    val reachability: Map<String, ProxyReachability> = emptyMap()
)
