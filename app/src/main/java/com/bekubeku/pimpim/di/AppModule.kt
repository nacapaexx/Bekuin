package com.bekubeku.pimpim.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.bekubeku.pimpim.data.local.BekuBekuDatabase
import com.bekubeku.pimpim.data.local.dao.CategoryDao
import com.bekubeku.pimpim.data.local.dao.ProductDao
import com.bekubeku.pimpim.data.local.entity.Category
import com.bekubeku.pimpim.data.local.entity.Product
import com.bekubeku.pimpim.utils.PreferencesManager
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        categoryDaoProvider: Provider<CategoryDao>,
        productDaoProvider: Provider<ProductDao>
    ): BekuBekuDatabase {
        return Room.databaseBuilder(
            context,
            BekuBekuDatabase::class.java,
            "bekubeku_database"
        )
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    val categoryDao = categoryDaoProvider.get()
                    val productDao = productDaoProvider.get()

                    val categories = listOf(
                        Category(id = 1, name = "Daging"),
                        Category(id = 2, name = "Sayuran"),
                        Category(id = 3, name = "Nugget"),
                        Category(id = 4, name = "Roti"),
                        Category(id = 5, name = "Lainnya")
                    )
                    categoryDao.insertCategories(categories)

                    val products = listOf(
                        Product(id = 1, name = "Daging Sapi Slice", categoryId = 1, price = 55000.0, stock = 50),
                        Product(id = 2, name = "Daging Ayam Fillet", categoryId = 1, price = 35000.0, stock = 70),
                        Product(id = 3, name = "Brokoli Beku", categoryId = 2, price = 15000.0, stock = 100),
                        Product(id = 4, name = "Buncis Beku", categoryId = 2, price = 12000.0, stock = 120),
                        Product(id = 5, name = "Nugget Ayam Original", categoryId = 3, price = 25000.0, stock = 80),
                        Product(id = 6, name = "Roti Burger", categoryId = 4, price = 18000.0, stock = 60),
                        Product(id = 7, name = "Kentang Goreng", categoryId = 5, price = 22000.0, stock = 200)
                    )
                    productDao.insertProducts(products)
                }
            }
        })
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideUserDao(db: BekuBekuDatabase) = db.userDao()

    @Provides
    fun provideProductDao(db: BekuBekuDatabase) = db.productDao()

    @Provides
    fun provideCategoryDao(db: BekuBekuDatabase) = db.categoryDao()

    @Provides
    fun provideTransactionDao(db: BekuBekuDatabase) = db.transactionDao()

    @Provides
    @Singleton
    fun providePreferencesManager(@ApplicationContext context: Context): PreferencesManager {
        return PreferencesManager(context)
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }
}