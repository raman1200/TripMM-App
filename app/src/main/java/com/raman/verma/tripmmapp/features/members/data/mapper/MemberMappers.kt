package com.raman.verma.tripmmapp.features.members.data.mapper

import com.raman.verma.tripmmapp.features.members.data.model.MemberEntity
import com.raman.verma.tripmmapp.features.members.domain.models.MemberData

fun MemberEntity.toMemberData() = MemberData(
    id = id,
    name = name,
    email = email,
    phone = phone
)

fun MemberData.toMemberEntity() = MemberEntity(
    id = id,
    name = name,
    email = email,
    phone = phone
)
