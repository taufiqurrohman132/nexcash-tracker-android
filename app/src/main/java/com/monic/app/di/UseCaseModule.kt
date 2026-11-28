package com.monic.app.di

import com.monic.app.core.domain.repository.CategoryRepository
import com.monic.app.feature.category.domain.usecase.CategoryUseCases
import com.monic.app.feature.category.domain.usecase.DeleteCategoryUseCase
import com.monic.app.feature.category.domain.usecase.GetCategoryByIdUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideCategoryUseCases(repository: CategoryRepository): CategoryUseCases {
        return CategoryUseCases(
            getCategoryById = GetCategoryByIdUseCase(repository),
            deleteCategory = DeleteCategoryUseCase(repository),
        )
    }
}
