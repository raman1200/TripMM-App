package com.raman.verma.tripmmapp.di

import com.raman.verma.tripmmapp.core.data.local.AppDatabase
import com.raman.verma.tripmmapp.features.members.data.local.MemberDao
import com.raman.verma.tripmmapp.features.members.data.local.MemberLocalDataSource
import com.raman.verma.tripmmapp.features.members.data.local.MemberLocalDataSourceImpl
import com.raman.verma.tripmmapp.features.members.data.repository.MemberRepositoryImpl
import com.raman.verma.tripmmapp.features.members.domain.repository.MemberRepository
import com.raman.verma.tripmmapp.features.members.domain.useCases.CreateMultipleMembersUseCase
import com.raman.verma.tripmmapp.features.members.domain.useCases.StreamAllMembersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MemberModule {

    @Provides
    @Singleton
    fun providesMemberDao(appDatabase: AppDatabase): MemberDao {
        return appDatabase.getMemberDao()
    }

    @Provides
    @Singleton
    fun providesMemberLocalDataSource(memberDao: MemberDao): MemberLocalDataSource {
        return MemberLocalDataSourceImpl(memberDao = memberDao)
    }

    @Provides
    @Singleton
    fun providesMemberRepository(memberLocalDataSource: MemberLocalDataSource): MemberRepository {
        return MemberRepositoryImpl(memberLocalDataSource = memberLocalDataSource)
    }

    @Provides
    @Singleton
    fun providesCreateMemberUseCase(memberRepository: MemberRepository) = CreateMemberUseCase(memberRepository)

    @Provides
    @Singleton
    fun providesCreateMultipleMembersUseCase(memberRepository: MemberRepository) = CreateMultipleMembersUseCase(memberRepository)

    @Provides
    @Singleton
    fun providesStreamAllMembersUseCase(memberRepository: MemberRepository) = StreamAllMembersUseCase(memberRepository)

}