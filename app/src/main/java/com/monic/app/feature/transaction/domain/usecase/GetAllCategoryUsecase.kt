package com.monic.app.feature.transaction.domain.usecase

import com.monic.app.core.domain.repository.CategoryRepository
import javax.inject.Inject

class GetAllCategoryUsecase @Inject constructor(
    private val repository: CategoryRepository,
) {
    operator fun invoke() = repository.getAllCategory()
}
