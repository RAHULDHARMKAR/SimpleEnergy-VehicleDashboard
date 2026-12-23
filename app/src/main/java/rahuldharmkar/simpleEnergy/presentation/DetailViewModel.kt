package rahuldharmkar.simpleEnergy.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import rahuldharmkar.simpleEnergy.domain.VehicleFailure
import rahuldharmkar.simpleEnergy.domain.VehicleRepository
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    repository: VehicleRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val id = savedStateHandle.get<String>("id").orEmpty()
    private val loader = Loader {
        if (id.isBlank()) throw VehicleFailure.InvalidRequest()
        repository.detail(id)
    }
    val state = loader.state

    init { refresh() }

    fun refresh() {
        viewModelScope.launch { loader.load() }
    }
}
