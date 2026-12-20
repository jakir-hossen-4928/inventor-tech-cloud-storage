package com.drdisagree.inventor.tech.cloud.drive.core.crypto

class KeyUnavailableException(name: String) :
    IllegalStateException("Key '$name' cannot be unwrapped on this device")
