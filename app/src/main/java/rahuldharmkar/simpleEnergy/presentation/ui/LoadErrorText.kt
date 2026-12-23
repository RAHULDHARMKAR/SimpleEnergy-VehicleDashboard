package rahuldharmkar.simpleEnergy.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import rahuldharmkar.simpleEnergy.R
import rahuldharmkar.simpleEnergy.presentation.LoadError

@Composable
internal fun LoadError.localizedMessage(): String = stringResource(when (this) {
    LoadError.CONNECTION -> R.string.error_connection
    LoadError.NOT_FOUND -> R.string.error_not_found
    LoadError.SERVICE -> R.string.error_service
    LoadError.INVALID_REQUEST -> R.string.error_invalid_request
    LoadError.INVALID_DATA -> R.string.error_invalid_data
})
