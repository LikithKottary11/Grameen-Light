package com.grameenlight.data.local

import androidx.room.TypeConverter
import com.grameenlight.domain.LightStatus
import com.grameenlight.domain.RepairStatus
import com.grameenlight.domain.UserRole

class Converters {
    @TypeConverter fun toLightStatus(value: String): LightStatus = LightStatus.valueOf(value)
    @TypeConverter fun fromLightStatus(value: LightStatus): String = value.name
    @TypeConverter fun toRepairStatus(value: String): RepairStatus = RepairStatus.valueOf(value)
    @TypeConverter fun fromRepairStatus(value: RepairStatus): String = value.name
    @TypeConverter fun toUserRole(value: String): UserRole = UserRole.valueOf(value)
    @TypeConverter fun fromUserRole(value: UserRole): String = value.name
}
