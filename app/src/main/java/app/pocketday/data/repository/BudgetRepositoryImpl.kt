package app.pocketday.data.repository

import app.pocketday.data.local.db.dao.BudgetDao
import app.pocketday.data.local.db.entity.BudgetEntity
import app.pocketday.data.local.datastore.UserPreferences
import app.pocketday.domain.model.Budget
import app.pocketday.domain.repository.BudgetRepository
import app.pocketday.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
    private val userPreferences: UserPreferences
) : BudgetRepository {

    override fun getBudgetForDate(date: String): Flow<Budget?> {
        return budgetDao.getByDateFlow(date).map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun getOrCreateBudget(date: String): Budget {
        val existing = budgetDao.getByDate(date)
        if (existing != null) {
            return existing.toDomain()
        }

        // Create new budget for the date
        val baseBudget = getBaseBudgetForDate(date)
        val carriedForward = calculateCarryForward(date)
        
        val entity = BudgetEntity(
            date = date,
            totalBudget = baseBudget + carriedForward,
            spent = 0.0,
            saved = 0.0,
            carriedForward = carriedForward,
            baseBudget = baseBudget,
            dayOfWeek = DateUtils.getDayOfWeek(date)
        )
        budgetDao.insert(entity)
        return entity.toDomain()
    }

    override suspend fun updateSpent(date: String, spent: Double) {
        budgetDao.updateSpent(date, spent)
    }

    override suspend fun updateSaved(date: String, saved: Double) {
        budgetDao.updateSaved(date, saved)
    }

    override suspend fun getTotalSavedBefore(date: String): Double {
        return budgetDao.getTotalSavedBefore(date) ?: 0.0
    }

    override fun getRecentBudgets(limit: Int): Flow<List<Budget>> {
        return budgetDao.getRecentBudgetsFlow(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    private suspend fun getBaseBudgetForDate(date: String): Double {
        val defaultBudget = userPreferences.dailyBudget.first()
        val weekendBudget = userPreferences.weekendBudget.first()
        
        return if (DateUtils.isWeekend(date)) {
            weekendBudget
        } else {
            defaultBudget
        }
    }

    private suspend fun calculateCarryForward(date: String): Double {
        val yesterday = DateUtils.yesterdayString()
        val yesterdayBudget = budgetDao.getByDate(yesterday)
        
        return if (yesterdayBudget != null) {
            val remaining = yesterdayBudget.totalBudget - yesterdayBudget.spent
            maxOf(0.0, remaining)
        } else {
            0.0
        }
    }

    private fun BudgetEntity.toDomain(): Budget {
        return Budget(
            date = date,
            totalBudget = totalBudget,
            spent = spent,
            saved = saved,
            carriedForward = carriedForward,
            baseBudget = baseBudget
        )
    }
}
