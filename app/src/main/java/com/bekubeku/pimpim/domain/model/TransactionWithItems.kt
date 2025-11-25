package com.bekubeku.pimpim.domain.model

import com.bekubeku.pimpim.data.local.entity.Transaction
import com.bekubeku.pimpim.data.local.entity.TransactionItem

data class TransactionWithItems(
    val transaction: Transaction,
    val items: List<TransactionItem>
)