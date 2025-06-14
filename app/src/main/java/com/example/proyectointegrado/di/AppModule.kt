package com.example.proyectointegrado.di

import android.content.Context
import com.example.proyectointegrado.data.ChatRepositoryImpl
import com.example.proyectointegrado.data.SolicitudRepositoryImpl
import com.example.proyectointegrado.data.UserPreferences
import com.example.proyectointegrado.data.UsuarioRepositoryImpl
import com.example.proyectointegrado.repository.ChatRepository
import com.example.proyectointegrado.repository.SolicitudRepository
import com.example.proyectointegrado.repository.UsuarioRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

//Archivo para la inyeccion de dependecias con hilt

@Module
@InstallIn(SingletonComponent::class )
class AppModule {
    @Provides
    fun provideFirebaseStrorage()=Firebase.storage

    @Provides
    fun provideFirebaseSFirestore()=Firebase.firestore

    @Provides
    fun provideFirebaseAuth()=Firebase.auth

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences {
        return UserPreferences(context)
    }

    @Provides
    fun provideUsuariosRepository(
        db:FirebaseFirestore
    ): UsuarioRepository = UsuarioRepositoryImpl(
        db = db
    )

    @Provides
    fun provideChatsRepository(
        db:FirebaseFirestore
    ): ChatRepository = ChatRepositoryImpl(
        db = db
    )
    @Provides
    fun providesolicitudRepository(
        db:FirebaseFirestore
    ): SolicitudRepository = SolicitudRepositoryImpl(
        db = db
    )
}