package com.monic.app.feature.category.domain.usecase

import com.monic.app.core.domain.repository.CategoryRepository
import com.monic.app.feature.category.domain.model.CategoryDeleteResolution
import javax.inject.Inject

class DeleteCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository,
) {
    suspend operator fun invoke(categoryId: String, resolution: CategoryDeleteResolution) {
        repository.deleteCategory(categoryId, resolution)
    }
}
