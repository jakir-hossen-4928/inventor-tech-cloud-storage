package com.drdisagree.inventor.tech.cloud.drive.data.mapper

import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.ExclusionEntity
import com.drdisagree.inventor.tech.cloud.drive.domain.model.Exclusion

fun ExclusionEntity.toDomain(): Exclusion = Exclusion(
    id = id,
    type = type,
    value = value,
    enabled = enabled,
    createdAt = createdAt
)
