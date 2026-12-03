package com.example.core.database

import kotlinx.coroutines.flow.Flow

class LaundryOrdersRepository(
    private val laundryOrderDao: LaundryOrderDao
) {
    fun observeAllOrders(): Flow<List<LaundryOrderEntity>> = laundryOrderDao.observeAllOrders()

    fun observeOrdersByStatus(status: LaundryOrderStatus): Flow<List<LaundryOrderEntity>> =
        laundryOrderDao.observeOrdersByStatus(status.name)

    suspend fun getOrderById(orderId: Long): LaundryOrderEntity? =
        laundryOrderDao.getOrderById(orderId)

    suspend fun createOrder(
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        serviceNames: List<String>,
        serviceIds: List<String>,
        priceXof: Long,
        notes: String = "",
        status: LaundryOrderStatus = LaundryOrderStatus.PENDING,
        nowMs: Long = System.currentTimeMillis()
    ): Long {
        val entity = LaundryOrderEntity(
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            customerAddress = customerAddress.trim(),
            servicesSummary = serviceNames.joinToString(" • "),
            serviceIdsCsv = serviceIds.joinToString(","),
            status = status.name,
            priceXof = priceXof.coerceAtLeast(0L),
            notes = notes.trim(),
            createdAtMs = nowMs,
            updatedAtMs = nowMs
        )
        return laundryOrderDao.insertOrder(entity)
    }

    suspend fun updateOrder(order: LaundryOrderEntity) {
        laundryOrderDao.updateOrder(order.copy(updatedAtMs = System.currentTimeMillis()))
    }

    suspend fun updateOrderStatus(
        orderId: Long,
        status: LaundryOrderStatus,
        nowMs: Long = System.currentTimeMillis()
    ) {
        laundryOrderDao.updateOrderStatus(
            orderId = orderId,
            status = status.name,
            updatedAtMs = nowMs
        )
    }

    suspend fun deleteOrder(orderId: Long) {
        laundryOrderDao.deleteOrderById(orderId)
    }
}
