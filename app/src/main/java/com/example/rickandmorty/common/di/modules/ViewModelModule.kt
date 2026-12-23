package com.example.rickandmorty.common.di.modules

import com.example.rickandmorty.dataSource.DataSourceRepo
import com.example.rickandmorty.domain.GetCharactersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
class ViewModelModule {
    @Provides
    fun provideGetPosts(dataSourceRepo: DataSourceRepo): GetCharactersUseCase {
        return GetCharactersUseCase(dataSourceRepo)
    }
}