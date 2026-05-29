package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("UPDATE users SET isApproved = :approved WHERE id = :id")
    suspend fun setUserApproval(id: String, approved: Boolean)

    @Delete
    suspend fun deleteUser(user: UserEntity)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY dateCreated DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query("UPDATE orders SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: String, status: String)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteOrderById(id: String)
}

@Dao
interface ShortageDao {
    @Query("SELECT * FROM shortages ORDER BY id DESC")
    fun getAllShortages(): Flow<List<ShortageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShortage(shortage: ShortageEntity)

    @Update
    suspend fun updateShortage(shortage: ShortageEntity)

    @Query("UPDATE shortages SET status = :status WHERE id = :id")
    suspend fun updateShortageStatus(id: Int, status: String)
}

@Dao
interface ProductionBatchDao {
    @Query("SELECT * FROM production_batches ORDER BY productionDate DESC")
    fun getAllBatches(): Flow<List<ProductionBatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: ProductionBatchEntity)

    @Update
    suspend fun updateBatch(batch: ProductionBatchEntity)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE roomId = :roomId ORDER BY timestamp ASC")
    fun getMessagesForRoom(roomId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)
}
