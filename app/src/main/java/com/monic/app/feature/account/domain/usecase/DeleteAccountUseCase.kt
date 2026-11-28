package com.monic.app.feature.account.domain.usecase

import com.monic.app.feature.account.domain.repository.AccountRepository
import javax.inject.Inject

class DeleteAccountUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(accountId: String) {
        accountRepository.deleteAccount(accountId)
    }
}