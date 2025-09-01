package com.example.fitnessfreaks.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnessfreaks.data.model.*
import com.example.fitnessfreaks.data.repository.FitnessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: FitnessRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState

    private val _currentAdmin = MutableStateFlow<AdminUser?>(null)
    val currentAdmin: StateFlow<AdminUser?> = _currentAdmin

    private val _appContent = MutableStateFlow<List<AppContent>>(emptyList())
    val appContent: StateFlow<List<AppContent>> = _appContent

    private val _exercises = MutableStateFlow<List<Exercise>>(emptyList())
    val exercises: StateFlow<List<Exercise>> = _exercises

    private val _packages = MutableStateFlow<List<SubscriptionPackage>>(emptyList())
    val packages: StateFlow<List<SubscriptionPackage>> = _packages

    private val _coupons = MutableStateFlow<List<Coupon>>(emptyList())
    val coupons: StateFlow<List<Coupon>> = _coupons

    fun adminLogin(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            repository.adminLogin(username, password).fold(
                onSuccess = { admin ->
                    _currentAdmin.value = admin
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoginSuccess = true
                    )
                    loadAdminData()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Admin login failed"
                    )
                }
            )
        }
    }

    private fun loadAdminData() {
        viewModelScope.launch {
            repository.getAllContent().collect { content ->
                _appContent.value = content
            }
        }
        viewModelScope.launch {
            repository.getAllExercises().collect { items ->
                _exercises.value = items
            }
        }
        viewModelScope.launch {
            repository.getAllPackages().collect { list ->
                _packages.value = list
            }
        }
        viewModelScope.launch {
            repository.getAllCoupons().collect { list ->
                _coupons.value = list
            }
        }
    }

    fun updateContent(key: String, value: String, type: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val content = AppContent(key = key, value = value, type = type)
            repository.updateContent(content).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Content updated successfully!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to update content"
                    )
                }
            )
        }
    }

    fun addExercise(
        name: String,
        description: String,
        instructions: String,
        bodyPart: String,
        equipment: String,
        difficulty: String,
        caloriesBurned: Int,
        gifUrl: String?
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val exercise = Exercise(
                name = name,
                description = description,
                instructions = instructions,
                bodyPart = bodyPart,
                equipment = equipment,
                difficulty = difficulty,
                caloriesBurned = caloriesBurned,
                gifUrl = gifUrl
            )
            repository.addExercise(exercise).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Exercise added successfully!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to add exercise"
                    )
                }
            )
        }
    }

    fun addSubscriptionPackage(
        name: String,
        description: String,
        price: Float,
        durationDays: Int,
        features: List<String>
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val pkg = SubscriptionPackage(
                name = name,
                description = description,
                price = price,
                durationDays = durationDays,
                features = features
            )
            repository.addPackage(pkg).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Package added successfully!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to add package"
                    )
                }
            )
        }
    }

    fun addCoupon(
        code: String,
        discountPercentage: Float,
        maxDiscount: Float,
        minAmount: Float,
        validFrom: String,
        validTo: String,
        usageLimit: Int
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val coupon = Coupon(
                code = code,
                discountPercentage = discountPercentage,
                maxDiscount = maxDiscount,
                minAmount = minAmount,
                validFrom = validFrom,
                validTo = validTo,
                usageLimit = usageLimit
            )
            repository.addCoupon(coupon).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Coupon added successfully!"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to add coupon"
                    )
                }
            )
        }
    }

    fun logout() {
        _currentAdmin.value = null
        _uiState.value = AdminUiState()
        _appContent.value = emptyList()
        _exercises.value = emptyList()
        _packages.value = emptyList()
        _coupons.value = emptyList()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }
}

data class AdminUiState(
    val isLoading: Boolean = false,
    val isLoginSuccess: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)
