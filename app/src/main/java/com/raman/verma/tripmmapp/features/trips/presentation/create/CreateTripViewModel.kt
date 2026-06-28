package com.raman.verma.tripmmapp.features.trips.presentation.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raman.verma.tripmmapp.core.data.result.DataResult
import com.raman.verma.tripmmapp.features.members.domain.models.MemberData
import com.raman.verma.tripmmapp.features.members.domain.useCases.CreateMembersUseCase
import com.raman.verma.tripmmapp.features.members.domain.useCases.StreamAllMembersUseCase
import com.raman.verma.tripmmapp.features.trips.domain.useCases.CreateTripUseCase
import com.raman.verma.tripmmapp.features.trips.presentation.create.CreateAction.StreamAllMembers
import com.raman.verma.tripmmapp.features.trips.presentation.create.CreateAction.ValidateAndInsertMembers
import com.raman.verma.tripmmapp.features.trips.presentation.create.CreateAction.ValidateAndInsertTripWithMembers
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateTripViewModel @Inject constructor(
    private val streamAllMembersUseCase: StreamAllMembersUseCase,
    private val createTripUseCase: CreateTripUseCase,
    private val createMembersUseCase: CreateMembersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CreateUiState>(CreateUiState())
    val uiState = _uiState.asStateFlow()

    private val _uiEffects = Channel<CreateTripEffect>()
    val uiEffects = _uiEffects.receiveAsFlow()

    init {
        handleAction(StreamAllMembers)
    }

    fun handleIntent(intent: CreateIntent) {
        when (intent) {
            is CreateIntent.CreateTrip -> handleAction(ValidateAndInsertTripWithMembers(intent.request))
            is CreateIntent.CreateMember -> handleAction(ValidateAndInsertMembers(intent.members))
        }
    }

    private fun handleAction(action: CreateAction) {
        when (action) {
            is ValidateAndInsertTripWithMembers -> {
                _uiState.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    when (val result = createTripUseCase(action.request)) {
                        is DataResult.Failure -> {
                            _uiState.update { it.copy(isLoading = false) }
                            _uiEffects.send(CreateTripEffect.ShowSnackbar(result.message))
                        }
                        is DataResult.Success -> {
                            _uiState.update { it.copy(isLoading = false) }
                            _uiEffects.send(CreateTripEffect.TripCreated)
                        }
                    }
                }
            }

            is ValidateAndInsertMembers -> {
                _uiState.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    when (val result = createMembersUseCase.invoke(action.members)) {
                        is DataResult.Failure -> {
                            _uiState.update { it.copy(isLoading = false) }
                            _uiEffects.send(CreateTripEffect.ShowSnackbar(result.message))
                        }
                        is DataResult.Success -> {
                            _uiState.update { it.copy(isLoading = false) }
                            _uiEffects.send(CreateTripEffect.MemberInserted)
                        }
                    }
                }
            }

            StreamAllMembers -> {
                _uiState.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    streamAllMembersUseCase.invoke().collect { result ->
                        when (result) {
                            is DataResult.Failure -> {
                                _uiState.update { it.copy(isLoading = false) }
                                _uiEffects.send(CreateTripEffect.ShowSnackbar(result.message))
                            }
                            is DataResult.Success<List<MemberData>> -> {
                                _uiState.update { it.copy(isLoading = false, availableMembers = result.data) }
                            }
                        }
                    }
                }
            }
        }
    }
}