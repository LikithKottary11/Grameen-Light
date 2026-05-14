package com.grameenlight.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.grameenlight.data.local.GrameenLightDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GrameenLightDatabase =
        Room.databaseBuilder(context, GrameenLightDatabase::class.java, "grameen_light.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun providePoleDao(db: GrameenLightDatabase) = db.streetPoleDao()
    @Provides fun provideComplaintDao(db: GrameenLightDatabase) = db.complaintDao()
    @Provides fun provideEnergyStatsDao(db: GrameenLightDatabase) = db.energyStatsDao()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}
