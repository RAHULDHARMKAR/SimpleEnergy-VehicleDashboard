package rahuldharmkar.simpleEnergy.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import rahuldharmkar.simpleEnergy.domain.VehicleRepository
import javax.inject.Inject

@HiltViewModel
class ListViewModel @Inject constructor(repository: VehicleRepository) : ViewModel() {
    private val loader = Loader { repository.list() }
    val state = loader.state

    init { refresh() }

    fun refresh() {
        viewModelScope.launch { loader.load() }
    }
}
