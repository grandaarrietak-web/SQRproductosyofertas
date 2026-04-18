package com.example.sqrproductosyofertas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sqrproductosyofertas.data.model.Customer
import com.example.sqrproductosyofertas.data.model.ProductPurchase
import com.example.sqrproductosyofertas.data.repository.CustomerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CustomerViewModel(private val repository: CustomerRepository) : ViewModel() {

    val allCustomers: StateFlow<List<Customer>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertCustomer(name: String, dni: String, phone: String?) {
        viewModelScope.launch {
            val newCustomer = Customer(
                name = name,
                dni = dni,
                phone = phone,
                qrCode = dni
            )
            repository.insertCustomer(newCustomer)
        }
    }

    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.updateCustomer(customer)
        }
    }

    fun addPoints(customerId: Int, points: Int) {
        viewModelScope.launch {
            repository.addPoints(customerId, points)
        }
    }

    fun subtractPoints(customerId: Int, points: Int) {
        viewModelScope.launch {
            repository.subtractPoints(customerId, points)
        }
    }

    fun registerProductPurchase(customerId: Int, productName: String, points: Int) {
        viewModelScope.launch {
            val purchase = ProductPurchase(
                customerId = customerId,
                productName = productName,
                pointsAwarded = points
            )
            repository.registerPurchase(purchase)
        }
    }

    fun redeemReward(customerId: Int, rewardName: String, pointsCost: Int) {
        viewModelScope.launch {
            val redemption = ProductPurchase(
                customerId = customerId,
                productName = "Canje: $rewardName",
                pointsAwarded = -pointsCost
            )
            repository.redeemReward(redemption)
        }
    }

    fun getPurchasesForCustomer(customerId: Int) = repository.getPurchasesForCustomer(customerId)

    suspend fun getCustomerByDni(dni: String): Customer? {
        return repository.getCustomerByDni(dni)
    }
}

class CustomerViewModelFactory(private val repository: CustomerRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CustomerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CustomerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
